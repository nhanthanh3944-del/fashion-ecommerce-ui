package com.example.shop.web;

import com.example.shop.model.User;
import com.example.shop.service.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name="LoginServlet", urlPatterns={"/login"})
public class LoginServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        String pass  = req.getParameter("password");
        String next  = req.getParameter("next");

        User u = dao.validateLogin(email, pass);
        if (u == null) {
            // Sai thông tin -> FORWARD về trang auth.jsp (không redirect)
            req.setAttribute("tab", "login");
            req.setAttribute("error", "Email hoặc mật khẩu không đúng.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;  // <-- bắt buộc
        }

        // Đúng -> lưu session và REDIRECT tới next/home
        req.getSession().setAttribute("user", u);

        // Nếu request là AJAX thì trả 204 thay vì redirect (tuỳ bạn có dùng hay không)
        if ("XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;  // <-- bắt buộc
        }

        if (next == null || next.isBlank()) next = req.getContextPath() + "/home";
        resp.sendRedirect(next);
        return;      // <-- bắt buộc
    }

}
