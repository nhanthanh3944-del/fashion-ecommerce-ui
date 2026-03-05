package com.example.shop.service;

import com.example.shop.model.CartItem;
import com.example.shop.model.Product;

import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * Quản lý giỏ hàng lưu trong session.
 * Dữ liệu thô: Map<productId, qty> gắn ở attribute "CART".
 */
public class CartService {

    public static final String CART_KEY = "CART";      // attribute tên "CART"
    private final ProductService productService = new ProductService();

    /** Lấy (hoặc khởi tạo) map giỏ hàng trong session. */
    @SuppressWarnings("unchecked")
    public Map<String, Integer> getCartMap(HttpSession session) {
        Object obj = session.getAttribute(CART_KEY);
        if (obj instanceof Map) return (Map<String, Integer>) obj;

        Map<String, Integer> map = new LinkedHashMap<>();
        session.setAttribute(CART_KEY, map);
        return map;
    }

    /** Thêm sản phẩm vào giỏ (cộng dồn số lượng). */
    public void add(HttpSession session, String productId, int qty) {
        if (productId == null || qty <= 0) return;
        Map<String, Integer> cart = getCartMap(session);
        int newQty = cart.getOrDefault(productId, 0) + qty;
        cart.put(productId, newQty);
    }

    /** Cập nhật nhiều mặt hàng (qty <= 0 thì xóa). */
    public void update(HttpSession session, Map<String, Integer> changes) {
        if (changes == null || changes.isEmpty()) return;
        Map<String, Integer> cart = getCartMap(session);
        for (Map.Entry<String, Integer> e : changes.entrySet()) {
            String id = e.getKey();
            int q = (e.getValue() == null) ? 0 : e.getValue();
            if (q <= 0) cart.remove(id);
            else cart.put(id, q);
        }
    }

    /** Xóa 1 mặt hàng. */
    public void remove(HttpSession session, String productId) {
        if (productId == null) return;
        getCartMap(session).remove(productId);
    }

    /** Xóa toàn bộ giỏ. */
    public void clear(HttpSession session) {
        getCartMap(session).clear();
    }

    /** Tổng số lượng item trong giỏ (tính theo qty). */
    public int count(HttpSession session) {
        int c = 0;
        for (int q : getCartMap(session).values()) c += q;
        return c;
    }

    /** Danh sách CartItem (để render/checkout). */
    public List<CartItem> items(HttpSession session) {
        Map<String, Integer> cart = getCartMap(session);
        if (cart.isEmpty()) return Collections.emptyList();

        List<CartItem> list = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cart.entrySet()) {
            String id = e.getKey();
            int qty = e.getValue() == null ? 0 : e.getValue();
            if (qty <= 0) continue;

            // ĐỔI tên hàm nếu ProductService của bạn khác (vd: findById)
            Product p = productService.getById(id);
            if (p != null) list.add(new CartItem(p, qty));
        }
        return list;
    }

    /** Tính tạm tính. */
    public double subtotal(HttpSession session) {
        double s = 0;
        for (CartItem it : items(session)) {
            s += it.getLineTotal().doubleValue(); // ✅ chuyển BigDecimal -> double
        }
        return s;
    }

}
