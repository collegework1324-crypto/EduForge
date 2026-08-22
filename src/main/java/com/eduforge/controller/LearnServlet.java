package com.eduforge.controller;

import com.eduforge.dao.ContentDAO;
import com.eduforge.dao.ProgressDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.LearningContent;
import com.eduforge.model.Topic;
import com.eduforge.model.User;
import com.eduforge.service.GamificationService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/learn")
public class LearnServlet extends HttpServlet {

    private TopicDAO topicDAO = new TopicDAO();
    private ContentDAO contentDAO = new ContentDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private GamificationService gamificationService = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String topicIdStr = req.getParameter("topicId");
        if (topicIdStr == null || topicIdStr.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/courses");
            return;
        }

        try {
            int topicId = Integer.parseInt(topicIdStr);
            Topic topic = topicDAO.getTopicById(topicId);
            if (topic == null) {
                resp.sendRedirect(req.getContextPath() + "/courses");
                return;
            }

            LearningContent content = contentDAO.getContentByTopic(topicId);
            req.setAttribute("topic", topic);
            req.setAttribute("content", content);

            // Mark topic as read and award XP if logged in student
            User user = SessionUtil.getLoggedInUser(req);
            if (user != null && "STUDENT".equalsIgnoreCase(user.getRole())) {
                progressDAO.updateTopicReadStatus(user.getId(), topicId, true);
                gamificationService.addXP(user, 10, "LEARN", "Read topic: " + topic.getTitle());
            }

            req.getRequestDispatcher("/WEB-INF/jsp/student/learn.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/courses");
        }
    }
}
