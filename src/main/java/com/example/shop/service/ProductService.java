package com.example.shop.service;

import com.example.shop.dao.ProductDAO;
import com.example.shop.model.Product;

import java.util.List;

public class ProductService {

    private final ProductDAO dao = new ProductDAO();

    /** Lấy sản phẩm mới nhất (ví dụ 8 sản phẩm) */
    public List<Product> newest(int limit) {
        try {
            return dao.findNewest(limit);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy sản phẩm mới: " + e.getMessage(), e);
        }
    }

    public List<Product> list(String q, String sort) {
        return list(q, "all", sort);
    }

    public List<Product> list(String q, String cat, String sort) {
        try {
            return dao.list(q, cat, sort);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách sản phẩm: " + e.getMessage(), e);
        }
    }

    public Product getById(String id) {
        try {
            return dao.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy sản phẩm theo id: " + e.getMessage(), e);
        }
    }
}
