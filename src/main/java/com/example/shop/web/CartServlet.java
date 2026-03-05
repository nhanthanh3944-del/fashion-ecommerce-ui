package com.example.shop.web;


import com.example.shop.model.CartItem;
import com.example.shop.service.CartService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;


@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {
private final CartService cartService = new CartService();


@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	HttpSession session = req.getSession();
	List<CartItem> items = cartService.items(session);
	req.setAttribute("items", items);
	req.setAttribute("subtotal", cartService.subtotal(session));
	req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
	}
}