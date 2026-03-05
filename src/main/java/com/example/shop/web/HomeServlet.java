package com.example.shop.web;

import com.example.shop.service.ProductService;
import com.example.shop.model.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String q    = req.getParameter("q");
        String cat  = req.getParameter("cat");
        String sort = req.getParameter("sort");

        boolean noQuery   = (q == null || q.isBlank());
        boolean noCat     = (cat == null || cat.isBlank() || "all".equalsIgnoreCase(cat));
        boolean noSort    = (sort == null || sort.isBlank());
        boolean isPureHome = noQuery && noCat && noSort;

        // Section “Sản phẩm mới” chỉ hiển thị ở trang chủ mặc định
        if (isPureHome) {
            List<Product> newProducts = productService.newest(8);
            req.setAttribute("newProducts", newProducts);

            // Tránh trùng ở lưới chính (chỉ khi pure home)
            Set<String> newIds = newProducts.stream()
                    .map(Product::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            List<Product> products = productService.list(q, cat, sort);
            products = products.stream()
                    .filter(p -> p.getId() != null && !newIds.contains(p.getId()))
                    .collect(Collectors.toList());

            req.setAttribute("products", products);
            req.setAttribute("showNewSection", true);
        } else {
            // Khi có q/cat/sort -> không hiển thị “Sản phẩm mới”, chỉ 1 lưới duy nhất
            List<Product> products = productService.list(q, cat, sort);
            req.setAttribute("products", products);
            req.setAttribute("showNewSection", false);
        }

        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
