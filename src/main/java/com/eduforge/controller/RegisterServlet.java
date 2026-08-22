package com.eduforge.controller;

import com.eduforge.dao.CourseDAO;
import com.eduforge.dao.SemesterDAO;
import com.eduforge.dao.UserDAO;
import com.eduforge.model.User;
import com.eduforge.util.PasswordUtil;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private SemesterDAO semesterDAO = new SemesterDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("courses", courseDAO.getAllCourses());
        req.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String courseIdStr = req.getParameter("courseId");
        String semesterIdStr = req.getParameter("semesterId");

        if (name == null || email == null || password == null || name.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            req.setAttribute("errorMessage", "All required fields must be filled!");
            req.setAttribute("courses", courseDAO.getAllCourses());
            req.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(req, resp);
            return;
        }

        if (!password.equals(confirmPassword)) {
            req.setAttribute("errorMessage", "Passwords do not match!");
            req.setAttribute("courses", courseDAO.getAllCourses());
            req.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(req, resp);
            return;
        }

        if (userDAO.findByEmail(email.trim()) != null) {
            req.setAttribute("errorMessage", "An account with this email already exists!");
            req.setAttribute("courses", courseDAO.getAllCourses());
            req.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(req, resp);
            return;
        }

        String salt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(password, salt);

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPasswordHash(passwordHash);
        user.setSalt(salt);
        user.setRole("STUDENT");

        try {
            if (courseIdStr != null && !courseIdStr.isEmpty()) user.setCourseId(Integer.parseInt(courseIdStr));
            if (semesterIdStr != null && !semesterIdStr.isEmpty()) user.setSemesterId(Integer.parseInt(semesterIdStr));
        } catch (NumberFormatException ignored) {}

        if (userDAO.createStudent(user)) {
            User loggedIn = userDAO.findByEmail(user.getEmail());
            SessionUtil.setLoggedInUser(req, loggedIn);
            resp.sendRedirect(req.getContextPath() + "/student/dashboard?registered=true");
        } else {
            req.setAttribute("errorMessage", "Registration failed due to a database error. Please try again.");
            req.setAttribute("courses", courseDAO.getAllCourses());
            req.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(req, resp);
        }
    }
}
