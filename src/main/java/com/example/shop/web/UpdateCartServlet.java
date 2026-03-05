package com.example.shop.web;


import com.example.shop.service.CartService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;


@WebServlet(name = "UpdateCartServlet", urlPatterns = {"/cart/update"})
public class UpdateCartServlet extends HttpServlet {
private final CartService cartService = new CartService();


@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
Map<String,Integer> changes = new LinkedHashMap<>();
String idOne = req.getParameter("id");
String qtyOne = req.getParameter("qty");
if (idOne != null && qtyOne != null) {
int q = 1; try { q = Integer.parseInt(qtyOne); } catch (Exception ignored) {}
changes.put(idOne, q);
} else {
String[] ids = req.getParameterValues("id");
String[] qtys = req.getParameterValues("qty");
if (ids != null && qtys != null && ids.length == qtys.length){
for (int i=0;i<ids.length;i++){
int q = 1; try { q = Integer.parseInt(qtys[i]); } catch (Exception ignored) {}
changes.put(ids[i], q);
}
}
}
cartService.update(req.getSession(), changes);


// If AJAX request, return 204 (no redirect); otherwise redirect to /cart
String h = req.getHeader("X-Requested-With");
if (h != null && h.equalsIgnoreCase("XMLHttpRequest")) {
resp.setStatus(204);
} else {
resp.sendRedirect(req.getContextPath() + "/cart");
}
}
}