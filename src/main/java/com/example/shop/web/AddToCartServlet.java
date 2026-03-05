package com.example.shop.web;


import com.example.shop.service.CartService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;


@WebServlet(name = "AddToCartServlet", urlPatterns = {"/cart/add"})
public class AddToCartServlet extends HttpServlet {
private final CartService cartService = new CartService();


@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	if (req.getSession().getAttribute("user") == null) {
		  String xhr = req.getHeader("X-Requested-With");
		  if ("XMLHttpRequest".equalsIgnoreCase(xhr)) {
		    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		  } else {
		    String next = req.getHeader("Referer");
		    if (next == null) next = req.getContextPath() + "/home";
		    resp.sendRedirect(req.getContextPath() + "/auth?tab=login&next="
		        + java.net.URLEncoder.encode(next, "UTF-8"));
		  }
		  return;
		}

    String id = req.getParameter("id");
    int qty = 1;
    try { qty = Integer.parseInt(req.getParameter("qty")); } catch (Exception ignored) {}

    cartService.add(req.getSession(), id, qty);

    // Nếu là request AJAX: trả 204 và kết thúc (không redirect)
    String xhr = req.getHeader("X-Requested-With");
    if ("XMLHttpRequest".equalsIgnoreCase(xhr)) {
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
        return;
    }

    // Không phải AJAX: quay lại trang trước, hoặc /cart nếu không có Referer
    String back = req.getHeader("Referer");
    if (back == null || back.isEmpty()) {
        back = req.getContextPath() + "/cart";
    }
    resp.sendRedirect(back);
}

@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
doPost(req, resp);
}
}