package com.eduforge.controller;

import com.eduforge.dao.ContentDAO;
import com.eduforge.dao.QuestionDAO;
import com.eduforge.dao.SubjectDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.LearningContent;
import com.eduforge.model.Question;
import com.eduforge.model.Subject;
import com.eduforge.model.Topic;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/quick-study")
public class QuickStudyServlet extends HttpServlet {

    private SubjectDAO subjectDAO = new SubjectDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private ContentDAO contentDAO = new ContentDAO();
    private QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String topicIdStr = req.getParameter("topicId");

        req.setAttribute("subjects", subjectDAO.getAllSubjects());
        req.setAttribute("topics", topicDAO.getAllTopics());

        if (topicIdStr != null && !topicIdStr.trim().isEmpty()) {
            try {
                int topicId = Integer.parseInt(topicIdStr);
                Topic topic = topicDAO.getTopicById(topicId);
                LearningContent content = contentDAO.getContentByTopic(topicId);
                List<Question> questions = questionDAO.getQuestionsByTopic(topicId);

                req.setAttribute("selectedTopic", topic);
                req.setAttribute("content", content);
                req.setAttribute("questions", questions);
            } catch (NumberFormatException ignored) {}
        }

        req.getRequestDispatcher("/WEB-INF/jsp/student/quick-study.jsp").forward(req, resp);
    }
}
