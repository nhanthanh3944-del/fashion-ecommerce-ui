package com.example.shop.web;

import com.example.shop.model.User;
import com.example.shop.service.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name="RegisterServlet", urlPatterns={"/register"})
public class RegisterServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name  = req.getParameter("name");
        String email = req.getParameter("email");
        String pass  = req.getParameter("password");
        String rep   = req.getParameter("repassword");

        if (name==null || name.isBlank() || email==null || email.isBlank() ||
            pass==null || pass.length()<6 || !pass.equals(rep)) {
            req.setAttribute("tab","register");
            req.setAttribute("error","Thông tin không hợp lệ (mật khẩu ≥ 6 ký tự và trùng xác nhận).");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }
        if (dao.emailExists(email)) {
            req.setAttribute("tab","register");
            req.setAttribute("error","Email đã tồn tại.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }
        User u = dao.create(name, email, pass);
        req.getSession().setAttribute("user", u);

        String next = req.getParameter("next");
        if (next == null || next.isBlank()) {
            next = req.getContextPath() + "/home";
        }
        resp.sendRedirect(next);
        return; // khuyến nghị thêm


    }
}
