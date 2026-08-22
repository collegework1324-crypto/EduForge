package com.eduforge.controller;

import com.eduforge.dao.UserDAO;
import com.eduforge.model.User;
import com.eduforge.util.PasswordUtil;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SessionUtil.isLoggedIn(req)) {
            User user = SessionUtil.getLoggedInUser(req);
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/student/dashboard");
            }
            return;
        }
        req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            req.setAttribute("errorMessage", "Email and Password are required!");
            req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, resp);
            return;
        }

        User user = userDAO.findByEmail(email.trim());
        if (user != null && PasswordUtil.verifyPassword(password.trim(), user.getSalt(), user.getPasswordHash())) {
            if ("INACTIVE".equalsIgnoreCase(user.getStatus())) {
                req.setAttribute("errorMessage", "Your account has been deactivated. Please contact support.");
                req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, resp);
                return;
            }

            // Transparent legacy hash migration to PBKDF2WithHmacSHA256
            if (PasswordUtil.isLegacyHash(password.trim(), user.getSalt(), user.getPasswordHash())) {
                String newSalt = PasswordUtil.generateSalt();
                String newPbkdf2Hash = PasswordUtil.hashPassword(password.trim(), newSalt);
                userDAO.updatePassword(user.getId(), newPbkdf2Hash, newSalt);
                user.setSalt(newSalt);
                user.setPasswordHash(newPbkdf2Hash);
            }

            SessionUtil.setLoggedInUser(req, user);

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/student/dashboard");
            }
        } else {
            req.setAttribute("errorMessage", "Invalid email or password. Please try again.");
            req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, resp);
        }
    }
}
