package com.example.shop.dao;

import com.example.shop.model.Product;
import com.example.shop.service.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private Product mapRow(ResultSet rs) throws SQLException {
        // Model Product: id, name, brand, imageUrl, price, oldPrice, newArrival
        return new Product(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("brand"),
                rs.getString("image_url"),
                rs.getDouble("price"),
                rs.getDouble("old_price"),
                rs.getBoolean("new_arrival")
        );
    }

    /** Lấy N sản phẩm mới nhất theo created_at DESC (fallback: new_arrival DESC) */
    public List<Product> findNewest(int limit) throws Exception {
        String sql =
                "SELECT " +
                "  CAST(ma_sp AS CHAR)      AS id, " +
                "  ten_sp                    AS name, " +
                "  COALESCE(thuong_hieu,'')  AS brand, " +
                "  COALESCE(hinh_anh,'')     AS image_url, " +
                "  COALESCE(gia,0)           AS price, " +
                "  COALESCE(gia_cu,0)        AS old_price, " +
                "  COALESCE(new_arrival,0)   AS new_arrival, " +
                "  COALESCE(ngay_tao, NOW()) AS created_at " +
                "FROM san_pham " +
                "WHERE COALESCE(trang_thai,1) = 1 " +
                "ORDER BY created_at DESC, new_arrival DESC " +
                "LIMIT ?";

        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    /** Tìm 1 sản phẩm theo id */
    public Product findById(String id) throws Exception {
        String sql =
                "SELECT " +
                "  CAST(ma_sp AS CHAR)      AS id, " +
                "  ten_sp                    AS name, " +
                "  COALESCE(thuong_hieu,'')  AS brand, " +
                "  COALESCE(hinh_anh,'')     AS image_url, " +
                "  COALESCE(gia,0)           AS price, " +
                "  COALESCE(gia_cu,0)        AS old_price, " +
                "  COALESCE(new_arrival,0)   AS new_arrival " +
                "FROM san_pham " +
                "WHERE ma_sp = ? AND COALESCE(trang_thai,1) = 1";

        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        }
    }

    /** Danh sách có filter q (tên/thương hiệu), cat (danh_muc hoặc 'sale'), sort. */
    public List<Product> list(String q, String cat, String sort) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(
            "SELECT " +
            "  CAST(ma_sp AS CHAR)      AS id, " +
            "  ten_sp                    AS name, " +
            "  COALESCE(thuong_hieu,'')  AS brand, " +
            "  COALESCE(hinh_anh,'')     AS image_url, " +
            "  COALESCE(gia,0)           AS price, " +
            "  COALESCE(gia_cu,0)        AS old_price, " +
            "  COALESCE(new_arrival,0)   AS new_arrival, " +
            "  COALESCE(ngay_tao,NOW())  AS created_at, " +
            "  NULLIF(TRIM(COALESCE(danh_muc,'')), '') AS category " +
            "FROM san_pham WHERE 1=1 AND COALESCE(trang_thai,1) = 1 "
        );

        List<Object> params = new ArrayList<>();

        // Tìm kiếm theo tên / thương hiệu
        if (q != null && !q.trim().isEmpty()) {
            sb.append(" AND (LOWER(ten_sp) LIKE ? OR LOWER(COALESCE(thuong_hieu,'')) LIKE ?) ");
            String like = "%" + q.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }

        // Lọc danh mục từ CSDL hoặc 'sale'
        String catNorm = (cat == null) ? "" : cat.trim().toLowerCase();
        if (!catNorm.isEmpty() && !"all".equals(catNorm)) {
            if ("sale".equals(catNorm)) {
                sb.append(" AND COALESCE(gia_cu,0) > COALESCE(gia,0) ");
            } else {
                sb.append(" AND LOWER(COALESCE(danh_muc,'')) = ? ");
                params.add(catNorm);
            }
        }

        // Sắp xếp
        String s = (sort == null) ? "" : sort;
        switch (s) {
            case "price-asc":
                sb.append(" ORDER BY price ASC, created_at DESC ");
                break;
            case "price-desc":
                sb.append(" ORDER BY price DESC, created_at DESC ");
                break;
            case "newest":
                sb.append(" ORDER BY created_at DESC, new_arrival DESC ");
                break;
            default:
                sb.append(" ORDER BY created_at DESC ");
        }

        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sb.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }
}
