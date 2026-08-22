package com.eduforge.controller;

import com.eduforge.dao.SubjectDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.Topic;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/topics")
public class AdminTopicServlet extends HttpServlet {

    private TopicDAO topicDAO = new TopicDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            topicDAO.deleteTopic(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/topics?msg=Topic Deleted");
            return;
        }

        req.setAttribute("topics", topicDAO.getAllTopics());
        req.setAttribute("subjects", subjectDAO.getAllSubjects());
        req.getRequestDispatcher("/WEB-INF/jsp/admin/topics.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String idStr = req.getParameter("id");
        String subjectIdStr = req.getParameter("subjectId");
        String topicOrderStr = req.getParameter("topicOrder");
        String title = req.getParameter("title");
        String description = req.getParameter("description");

        Topic topic = new Topic();
        if (subjectIdStr != null && !subjectIdStr.isEmpty()) topic.setSubjectId(Integer.parseInt(subjectIdStr));
        topic.setTopicOrder(topicOrderStr != null && !topicOrderStr.isEmpty() ? Integer.parseInt(topicOrderStr) : 1);
        topic.setTitle(title != null ? title.trim() : "");
        topic.setDescription(description != null ? description.trim() : "");

        if (idStr != null && !idStr.trim().isEmpty()) {
            topic.setId(Integer.parseInt(idStr));
            topicDAO.updateTopic(topic);
        } else {
            topicDAO.createTopic(topic);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/topics?msg=Topic Saved");
    }
}
