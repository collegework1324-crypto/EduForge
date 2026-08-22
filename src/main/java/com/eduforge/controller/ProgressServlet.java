package com.eduforge.controller;

import com.eduforge.dao.BadgeDAO;
import com.eduforge.dao.ProgressDAO;
import com.eduforge.dao.TestDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.*;
import com.eduforge.service.GamificationService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/progress")
public class ProgressServlet extends HttpServlet {

    private ProgressDAO progressDAO = new ProgressDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private TestDAO testDAO = new TestDAO();
    private BadgeDAO badgeDAO = new BadgeDAO();
    private GamificationService gamificationService = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<StudentProgress> topicProgressList = progressDAO.getAllTopicProgressForStudent(user.getId());
        List<Topic> weakTopics = topicDAO.getWeakTopicsForStudent(user.getId());
        List<TestAttempt> testAttempts = testDAO.getTestAttemptsByUser(user.getId());
        List<Badge> badges = badgeDAO.getAllBadgesWithUserStatus(user.getId());

        int totalAttempted = progressDAO.getTotalQuestionsAttempted(user.getId());
        double overallAccuracy = progressDAO.getOverallAccuracy(user.getId());

        req.setAttribute("topicProgressList", topicProgressList);
        req.setAttribute("weakTopics", weakTopics);
        req.setAttribute("testAttempts", testAttempts);
        req.setAttribute("badges", badges);
        req.setAttribute("totalAttempted", totalAttempted);
        req.setAttribute("overallAccuracy", String.format("%.1f", overallAccuracy));
        req.setAttribute("levelTitle", gamificationService.getLevelTitle(user.getLevel()));

        req.getRequestDispatcher("/WEB-INF/jsp/student/progress.jsp").forward(req, resp);
    }
}
