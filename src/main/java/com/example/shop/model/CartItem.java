package com.example.shop.model;

import java.math.BigDecimal;

/**
 * Một dòng hàng trong giỏ/đơn hàng.
 * Tương thích:
 * - CartService: new CartItem(Product p, int qty)
 * - OrderDAO: dùng getProductId() (long), getUnitPrice() (BigDecimal), getQuantity()
 */
public class CartItem {
    // Giữ tham chiếu Product để JSP render (name, price, ...)
    private Product product;

    // Lưu sẵn các giá trị “ổn định” để tính toán/ghi DB
    private String productId;           // String vì CartService dùng key String
    private String productName;
    private BigDecimal unitPrice;       // LUÔN lưu BigDecimal để tính tiền
    private int quantity;

    public CartItem() { }

    /** Dùng cho CartService: tạo từ Product + số lượng (không cần setter của Product). */
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;

        // Lấy id & name từ Product (không cần setter)
        if (product != null) {
            // id có thể là String/Long..., dùng toString() để linh hoạt
            this.productId = String.valueOf(product.getId());
            this.productName = String.valueOf(product.getName());

            // GIẢ ĐỊNH: Product.getPrice() là double (phổ biến trong các mẫu)
            // Nếu của bạn là BigDecimal, đổi dòng dưới thành: this.unitPrice = product.getPrice();
            this.unitPrice = BigDecimal.valueOf(product.getPrice());
        } else {
            this.productId = null;
            this.productName = null;
            this.unitPrice = BigDecimal.ZERO;
        }
    }

    /** Tùy chọn: dùng cho các nơi muốn truyền trực tiếp id/price/qty. */
    public CartItem(String productId, BigDecimal unitPrice, int quantity) {
        this.product = null; // không cần Product
        this.productId = productId;
        this.productName = null;
        this.unitPrice = (unitPrice == null ? BigDecimal.ZERO : unitPrice);
        this.quantity = quantity;
    }

    // ---------------- Getters/Setters nhẹ ----------------
    public Product getProduct() {
        return product;
    }

    public String getProductIdText() {
        return productId != null ? productId
                : (product != null && product.getId() != null ? String.valueOf(product.getId()) : null);
    }

    /** OrderDAO đang cần long productId -> cố gắng parse từ chuỗi/id của Product. */
    public long getProductId() {
        // Nếu Product.getId() là Number -> lấy thẳng
        Object idObj = (product != null) ? product.getId() : null;
        if (idObj instanceof Number) return ((Number) idObj).longValue();
        if (idObj != null) {
            try { return Long.parseLong(String.valueOf(idObj)); }
            catch (NumberFormatException ignore) {}
        }
        return 0L; // 0 sẽ gây lỗi FK, nên bạn có thể ném lỗi sớm thay vì trả 0
    }


    public String getProductName() {
        return productName != null ? productName
                : (product != null ? String.valueOf(product.getName()) : null);
    }

    public BigDecimal getUnitPrice() {
        if (unitPrice != null) return unitPrice;
        if (product != null) {
            // Nếu Product.getPrice() là double: chuyển sang BigDecimal
            return BigDecimal.valueOf(product.getPrice());
        }
        return BigDecimal.ZERO;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    /** Thành tiền dòng = unitPrice * quantity (dùng BigDecimal, không multiply trên double). */
    public BigDecimal getLineTotal() {
        return getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
