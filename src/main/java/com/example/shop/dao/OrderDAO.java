package com.example.shop.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.List;
import com.example.shop.model.CartItem;

public class OrderDAO {
  private final String url = "jdbc:mysql://localhost:3306/fashop?useSSL=false&serverTimezone=UTC";
  private final String user = "root";
  private final String pass = "1234";

  public long checkout(
      Long userId,                 // có thể null nếu khách vãng lai
      String hoTen, String sdt, String diaChi, String email,
      String phuongThuc,
      List<CartItem> cart
  ) throws Exception {
    if (cart == null || cart.isEmpty()) throw new Exception("Giỏ hàng trống");

    Connection cn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
      cn = DriverManager.getConnection(url, user, pass);
      cn.setAutoCommit(false);

      // 1) Tạo / lấy khách hàng
      Long maKh = null;
      if (email != null && !email.isEmpty()) {
        ps = cn.prepareStatement("SELECT ma_kh FROM khach_hang WHERE email=?");
        ps.setString(1, email);
        rs = ps.executeQuery();
        if (rs.next()) maKh = rs.getLong(1);
        rs.close(); ps.close();
      }
      if (maKh == null) {
        ps = cn.prepareStatement(
          "INSERT INTO khach_hang(ho_ten,sdt,email,dia_chi) VALUES(?,?,?,?)",
          Statement.RETURN_GENERATED_KEYS
        );
        ps.setString(1, hoTen);
        ps.setString(2, sdt);
        ps.setString(3, email);
        ps.setString(4, diaChi);
        ps.executeUpdate();
        rs = ps.getGeneratedKeys();
        if (rs.next()) maKh = rs.getLong(1);
        rs.close(); ps.close();
      }

      // 2) Tính tổng tiền từ giỏ
      BigDecimal tong = BigDecimal.ZERO;
      for (CartItem it : cart) {
        tong = tong.add(it.getUnitPrice().multiply(BigDecimal.valueOf(it.getQuantity())));
      }

      // 3) Tạo hóa đơn
      long maHd;
      ps = cn.prepareStatement(
        "INSERT INTO hoa_don(user_id, ma_kh, tong_tien, phuong_thuc, trang_thai) VALUES(?,?,?,?,?)",
        Statement.RETURN_GENERATED_KEYS
      );
      if (userId == null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, userId);
      ps.setLong(2, maKh);
      ps.setBigDecimal(3, tong);
      ps.setString(4, phuongThuc);
      ps.setString(5, "PENDING");
      ps.executeUpdate();
      rs = ps.getGeneratedKeys();
      if (!rs.next()) throw new SQLException("Không lấy được mã hóa đơn");
      maHd = rs.getLong(1);
      rs.close(); ps.close();

      // ========================
      // 4) Thêm chi tiết hóa đơn
      // ========================
      PreparedStatement psFindById = cn.prepareStatement(
          "SELECT ma_sp FROM san_pham WHERE ma_sp=? FOR UPDATE"
      );
      PreparedStatement psFindByName = cn.prepareStatement(
          "SELECT ma_sp FROM san_pham WHERE ten_sp=? LIMIT 1 FOR UPDATE"
      );
      PreparedStatement psInsertSp = cn.prepareStatement(
          "INSERT INTO san_pham(ten_sp, gia, so_luong, trang_thai) VALUES(?,?,?,1)",
          Statement.RETURN_GENERATED_KEYS
      );
      PreparedStatement psInsertCT = cn.prepareStatement(
          "INSERT INTO chi_tiet_hoa_don(ma_hd,ma_sp,so_luong,don_gia) VALUES(?,?,?,?)"
      );

      for (CartItem it : cart) {
        Long maSp = null;

        // 4.1 Thử theo ID số (nếu parse được)
        long pid = 0L;
        try { pid = it.getProductId(); } catch (Exception ignore) {}
        if (pid > 0) {
          psFindById.setLong(1, pid);
          try (ResultSet r = psFindById.executeQuery()) {
            if (r.next()) maSp = r.getLong(1);
          }
        }

        // 4.2 Nếu chưa có -> tìm theo tên sản phẩm
        if (maSp == null) {
          String name = null;
          if (it.getProduct() != null) name = String.valueOf(it.getProduct().getName());
          if (name != null && !name.isEmpty()) {
            psFindByName.setString(1, name);
            try (ResultSet r2 = psFindByName.executeQuery()) {
              if (r2.next()) {
                maSp = r2.getLong(1);
              } else {
                // 4.3 Không có trong DB -> tạo mới nhanh với giá hiện tại
                psInsertSp.setString(1, name);
                psInsertSp.setBigDecimal(2, it.getUnitPrice()); // giá tại thời điểm mua
                psInsertSp.setInt(3, 100000); // tồn kho lớn để tránh trigger âm
                psInsertSp.executeUpdate();
                try (ResultSet gk = psInsertSp.getGeneratedKeys()) {
                  if (gk.next()) maSp = gk.getLong(1);
                }
              }
            }
          }
        }

        if (maSp == null) {
          throw new SQLException("San pham khong ton tai va khong the tao moi (item: " +
              (it.getProduct() != null ? it.getProduct().getName() : "N/A") + ")");
        }

        // 4.4 Ghi chi tiết (trigger BEFORE INSERT sẽ trừ tồn)
        psInsertCT.setLong(1, maHd);
        psInsertCT.setLong(2, maSp);
        psInsertCT.setInt(3, it.getQuantity());
        psInsertCT.setBigDecimal(4, it.getUnitPrice());
        psInsertCT.addBatch();

        // Log hỗ trợ debug
        System.out.println("[CTHD] ma_sp=" + maSp + ", name=" +
            (it.getProduct()!=null?it.getProduct().getName():"N/A") +
            ", qty=" + it.getQuantity() + ", price=" + it.getUnitPrice());
      }

      psInsertCT.executeBatch();

      // đóng statement phụ
      psFindById.close();
      psFindByName.close();
      psInsertSp.close();
      psInsertCT.close();

      // 5) Commit
      cn.commit();
      return maHd;
    } catch (Exception ex) {
      if (cn != null) cn.rollback();
      throw ex;
    } finally {
      if (rs != null) try { rs.close(); } catch (Exception ignore) {}
      if (ps != null) try { ps.close(); } catch (Exception ignore) {}
      if (cn != null) try { cn.close(); } catch (Exception ignore) {}
    }
  }
}
