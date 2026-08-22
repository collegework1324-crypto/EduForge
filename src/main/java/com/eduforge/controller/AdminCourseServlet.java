package com.eduforge.controller;

import com.eduforge.dao.CourseDAO;
import com.eduforge.model.Course;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/courses")
public class AdminCourseServlet extends HttpServlet {

    private CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            courseDAO.deleteCourse(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/courses?msg=Course Deleted");
            return;
        }

        req.setAttribute("courses", courseDAO.getAllCourses());
        req.getRequestDispatcher("/WEB-INF/jsp/admin/courses.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String idStr = req.getParameter("id");
        String code = req.getParameter("code");
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String icon = req.getParameter("icon");

        Course course = new Course();
        course.setCode(code != null ? code.trim() : "");
        course.setName(name != null ? name.trim() : "");
        course.setDescription(description != null ? description.trim() : "");
        course.setIcon(icon != null && !icon.isEmpty() ? icon.trim() : "book");

        if (idStr != null && !idStr.trim().isEmpty()) {
            course.setId(Integer.parseInt(idStr));
            courseDAO.updateCourse(course);
        } else {
            courseDAO.createCourse(course);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/courses?msg=Course Saved Successfully");
    }
}
