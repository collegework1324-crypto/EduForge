package com.eduforge.controller;

import com.eduforge.dao.UserDAO;
import com.eduforge.model.User;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/students")
public class AdminStudentServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            userDAO.deleteUser(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/students?msg=Student Account Deleted");
            return;
        } else if ("toggleStatus".equalsIgnoreCase(action) && idStr != null) {
            User u = userDAO.findById(Integer.parseInt(idStr));
            if (u != null) {
                u.setStatus("ACTIVE".equalsIgnoreCase(u.getStatus()) ? "INACTIVE" : "ACTIVE");
                userDAO.updateUser(u);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/students?msg=Status Updated");
            return;
        }

        List<User> students = userDAO.getAllUsers();
        req.setAttribute("students", students);
        req.getRequestDispatcher("/WEB-INF/jsp/admin/students.jsp").forward(req, resp);
    }
}
