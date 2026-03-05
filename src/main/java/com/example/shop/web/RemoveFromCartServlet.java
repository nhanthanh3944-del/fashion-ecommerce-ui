package com.example.shop.web;


import com.example.shop.service.CartService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;


@WebServlet(name = "RemoveFromCartServlet", urlPatterns = {"/cart/remove"})
public class RemoveFromCartServlet extends HttpServlet {
private final CartService cartService = new CartService();


@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
cartService.remove(req.getSession(), req.getParameter("id"));
resp.sendRedirect(req.getContextPath() + "/cart");
}
}