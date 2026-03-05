package com.example.shop.web;

import com.example.shop.dao.OrderDAO;
import com.example.shop.model.CartItem;
import com.example.shop.service.CartService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private final CartService cartService = new CartService();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1) Đặt encoding TRƯỚC khi đọc tham số
        req.setCharacterEncoding("UTF-8");

        // 2) Lấy session (không tự tạo mới)
        HttpSession session = req.getSession(false);

        // (Tuỳ chọn) Bắt buộc đăng nhập trước khi checkout
        // Nếu bạn chưa dùng đăng nhập thì có thể comment khối if này.
        if (session == null || session.getAttribute("user") == null) {
            String next = req.getContextPath() + "/cart";
            resp.sendRedirect(req.getContextPath() + "/auth?tab=login&next=" +
                    URLEncoder.encode(next, StandardCharsets.UTF_8.name()));
            return;
        }

        // 3) Lấy giỏ hàng từ CartService (List<CartItem>) & tổng tiền
        List<CartItem> items = cartService.items(session);
        if (items == null || items.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        double total = cartService.subtotal(session);

        // 4) Lấy thông tin form (đúng tên field trong checkout.jsp)
        String hoTen  = trimOrNull(req.getParameter("fullName"));
        String sdt    = trimOrNull(req.getParameter("phone"));
        String email  = trimOrNull(req.getParameter("email"));
        String diaChi = trimOrNull(req.getParameter("address"));
        String pm     = trimOrNull(req.getParameter("paymentMethod"));

        // Validate tối thiểu: họ tên bắt buộc
        if (hoTen == null || hoTen.isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập Họ tên");
            req.setAttribute("items", items);
            req.setAttribute("total", total);
            req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
            return;
        }

        // 5) userId (nếu có đăng nhập): bạn lưu sẵn trong session "authUserId"
        Long userId = null;
        Object uid = session.getAttribute("authUserId");
        if (uid instanceof Number) {
            userId = ((Number) uid).longValue();
        }

        try {
            // 6) Lưu hóa đơn + chi tiết vào DB (OrderDAO.expect: List<CartItem>)
            long maHd = orderDAO.checkout(userId, hoTen, sdt, diaChi, email, pm, items);

            // Gợi ý mã hiển thị
            String orderNo = (maHd > 0) ? ("HD" + maHd) : ("OD" + System.currentTimeMillis());

            // 7) Xoá giỏ sau khi đặt hàng thành công
            cartService.clear(session);

            // 8) Forward sang trang thành công (hiển thị `orderNo`, `items`, `total`)
            req.setAttribute("orderNo", orderNo);
            req.setAttribute("items", items);
            req.setAttribute("total", total);
            req.getRequestDispatcher("/WEB-INF/views/checkout-success.jsp").forward(req, resp);

            // Nếu muốn redirect thay vì forward:
            // resp.sendRedirect(req.getContextPath() + "/checkout-success?maHd=" + maHd);

        } catch (Exception e) {
            // Ví dụ: trigger kiểm tồn kho báo hết hàng, giỏ rỗng, v.v.
            req.setAttribute("error", e.getMessage());
            req.setAttribute("items", items);
            req.setAttribute("total", total);
            req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
        }
    }
    private String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
        }
}
