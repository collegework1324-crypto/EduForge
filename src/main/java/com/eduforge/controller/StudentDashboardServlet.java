package com.eduforge.controller;

import com.eduforge.dao.*;
import com.eduforge.model.*;
import com.eduforge.service.GamificationService;
import com.eduforge.service.RecommendationService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private TestDAO testDAO = new TestDAO();
    private ActivityDAO activityDAO = new ActivityDAO();
    private RecommendationService recommendationService = new RecommendationService();
    private GamificationService gamificationService = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Refresh latest user data
        User freshUser = userDAO.findById(user.getId());
        if (freshUser != null) {
            SessionUtil.setLoggedInUser(req, freshUser);
            user = freshUser;
        }

        // Gamification title
        String levelTitle = gamificationService.getLevelTitle(user.getLevel());
        req.setAttribute("levelTitle", levelTitle);

        // Progress metrics
        int questionsAttempted = progressDAO.getTotalQuestionsAttempted(user.getId());
        double overallAccuracy = progressDAO.getOverallAccuracy(user.getId());
        List<TestAttempt> testAttempts = testDAO.getTestAttemptsByUser(user.getId());
        int testsCompleted = testAttempts.size();

        req.setAttribute("questionsAttempted", questionsAttempted);
        req.setAttribute("overallAccuracy", String.format("%.1f", overallAccuracy));
        req.setAttribute("testsCompleted", testsCompleted);

        // Subject progress list
        List<Subject> subjects = null;
        if (user.getCourseId() != null) {
            subjects = subjectDAO.getSubjectsByCourseId(user.getCourseId());
        }
        if (subjects == null || subjects.isEmpty()) {
            subjects = subjectDAO.getAllSubjects();
        }
        for (Subject sub : subjects) {
            double pct = progressDAO.getSubjectProgressPercentage(user.getId(), sub.getId());
            sub.setProgressPercentage(pct);
        }
        req.setAttribute("subjects", subjects);

        // Weak topics & Recommendations
        List<Topic> weakTopics = topicDAO.getWeakTopicsForStudent(user.getId());
        req.setAttribute("weakTopics", weakTopics);

        List<RecommendationService.RecommendationItem> recommendations = recommendationService.getRecommendationsForStudent(user.getId());
        req.setAttribute("recommendations", recommendations);

        // Recent Activity
        List<ActivityLog> recentActivities = activityDAO.getRecentActivities(user.getId(), 5);
        req.setAttribute("recentActivities", recentActivities);

        req.getRequestDispatcher("/WEB-INF/jsp/student/dashboard.jsp").forward(req, resp);
    }
}
