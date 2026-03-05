package com.example.shop.web;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebFilter(urlPatterns = {"/cart", "/cart/*", "/checkout"})
public class AuthFilter implements Filter  {
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp = (HttpServletResponse) response;

    Object user = req.getSession().getAttribute("user");
    if (user == null) {
      String next = req.getRequestURI()
          + (req.getQueryString() != null ? "?" + req.getQueryString() : "");
      String xhr = req.getHeader("X-Requested-With");
      if ("XMLHttpRequest".equalsIgnoreCase(xhr)) {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 cho JS bắt
      } else {
        resp.sendRedirect(req.getContextPath() + "/auth?tab=login&next="
            + URLEncoder.encode(next, StandardCharsets.UTF_8.name()));
      }
      return;
    }
    chain.doFilter(request, response);
  }
}
