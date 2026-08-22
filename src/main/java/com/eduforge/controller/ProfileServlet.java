package com.eduforge.controller;

import com.eduforge.dao.BadgeDAO;
import com.eduforge.dao.CourseDAO;
import com.eduforge.dao.ProgressDAO;
import com.eduforge.dao.UserDAO;
import com.eduforge.model.Badge;
import com.eduforge.model.User;
import com.eduforge.service.GamificationService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/profile", "/profile/edit"})
public class ProfileServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private BadgeDAO badgeDAO = new BadgeDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private GamificationService gamificationService = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User freshUser = userDAO.findById(user.getId());
        if (freshUser != null) {
            SessionUtil.setLoggedInUser(req, freshUser);
            user = freshUser;
        }

        List<Badge> earnedBadges = badgeDAO.getEarnedBadges(user.getId());
        int questionsAttempted = progressDAO.getTotalQuestionsAttempted(user.getId());
        double accuracy = progressDAO.getOverallAccuracy(user.getId());

        req.setAttribute("user", user);
        req.setAttribute("earnedBadges", earnedBadges);
        req.setAttribute("questionsAttempted", questionsAttempted);
        req.setAttribute("accuracy", String.format("%.1f", accuracy));
        req.setAttribute("levelTitle", gamificationService.getLevelTitle(user.getLevel()));
        req.setAttribute("courses", courseDAO.getAllCourses());

        req.getRequestDispatcher("/WEB-INF/jsp/student/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String name = req.getParameter("name");
        String courseIdStr = req.getParameter("courseId");
        String semesterIdStr = req.getParameter("semesterId");

        if (name != null && !name.trim().isEmpty()) {
            user.setName(name.trim());
        }

        try {
            if (courseIdStr != null && !courseIdStr.isEmpty()) user.setCourseId(Integer.parseInt(courseIdStr));
            if (semesterIdStr != null && !semesterIdStr.isEmpty()) user.setSemesterId(Integer.parseInt(semesterIdStr));
        } catch (NumberFormatException ignored) {}

        userDAO.updateUser(user);
        SessionUtil.setLoggedInUser(req, userDAO.findById(user.getId()));

        resp.sendRedirect(req.getContextPath() + "/profile?updated=true");
    }
}
