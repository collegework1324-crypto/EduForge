package com.eduforge.controller;

import com.eduforge.dao.CourseDAO;
import com.eduforge.dao.SemesterDAO;
import com.eduforge.dao.SubjectDAO;
import com.eduforge.model.Subject;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/subjects")
public class AdminSubjectServlet extends HttpServlet {

    private SubjectDAO subjectDAO = new SubjectDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private SemesterDAO semesterDAO = new SemesterDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            subjectDAO.deleteSubject(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/subjects?msg=Subject Deleted");
            return;
        }

        req.setAttribute("subjects", subjectDAO.getAllSubjects());
        req.setAttribute("courses", courseDAO.getAllCourses());
        req.getRequestDispatcher("/WEB-INF/jsp/admin/subjects.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String idStr = req.getParameter("id");
        String semesterIdStr = req.getParameter("semesterId");
        String code = req.getParameter("code");
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String icon = req.getParameter("icon");

        Subject subject = new Subject();
        if (semesterIdStr != null && !semesterIdStr.isEmpty()) subject.setSemesterId(Integer.parseInt(semesterIdStr));
        subject.setCode(code != null ? code.trim() : "");
        subject.setName(name != null ? name.trim() : "");
        subject.setDescription(description != null ? description.trim() : "");
        subject.setIcon(icon != null && !icon.isEmpty() ? icon.trim() : "code");

        if (idStr != null && !idStr.trim().isEmpty()) {
            subject.setId(Integer.parseInt(idStr));
            subjectDAO.updateSubject(subject);
        } else {
            subjectDAO.createSubject(subject);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/subjects?msg=Subject Saved");
    }
}
