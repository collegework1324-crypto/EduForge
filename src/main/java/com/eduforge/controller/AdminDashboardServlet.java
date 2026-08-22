package com.eduforge.controller;

import com.eduforge.dao.*;
import com.eduforge.model.User;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private QuestionDAO questionDAO = new QuestionDAO();
    private TestDAO testDAO = new TestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int totalStudents = userDAO.getTotalStudentCount();
        int totalCourses = courseDAO.getAllCourses().size();
        int totalSubjects = subjectDAO.getAllSubjects().size();
        int totalTopics = topicDAO.getAllTopics().size();
        int totalQuestions = questionDAO.getAllQuestions().size();
        int totalTests = testDAO.getAllTests().size();

        req.setAttribute("totalStudents", totalStudents);
        req.setAttribute("totalCourses", totalCourses);
        req.setAttribute("totalSubjects", totalSubjects);
        req.setAttribute("totalTopics", totalTopics);
        req.setAttribute("totalQuestions", totalQuestions);
        req.setAttribute("totalTests", totalTests);
        req.setAttribute("recentStudents", userDAO.getAllUsers());

        req.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(req, resp);
    }
}
