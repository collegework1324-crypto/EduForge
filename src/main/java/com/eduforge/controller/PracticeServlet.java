package com.eduforge.controller;

import com.eduforge.dao.QuestionDAO;
import com.eduforge.dao.SubjectDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.Question;
import com.eduforge.model.Subject;
import com.eduforge.model.Topic;
import com.eduforge.model.User;
import com.eduforge.service.PracticeService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/practice", "/practice/submit"})
public class PracticeServlet extends HttpServlet {

    private QuestionDAO questionDAO = new QuestionDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private PracticeService practiceService = new PracticeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String topicIdStr = req.getParameter("topicId");
        String type = req.getParameter("type"); // MCQ, OUTPUT_PREDICTION, DEBUGGING, PROGRAMMING

        List<Question> questions;
        Topic selectedTopic = null;

        if (topicIdStr != null && !topicIdStr.trim().isEmpty()) {
            int topicId = Integer.parseInt(topicIdStr);
            selectedTopic = topicDAO.getTopicById(topicId);
            if (type != null && !type.trim().isEmpty()) {
                questions = questionDAO.getQuestionsByTopicAndType(topicId, type.toUpperCase());
            } else {
                questions = questionDAO.getQuestionsByTopic(topicId);
            }
        } else if (type != null && !type.trim().isEmpty()) {
            questions = questionDAO.getQuestionsByType(type.toUpperCase());
        } else {
            questions = questionDAO.getAllQuestions();
        }

        req.setAttribute("selectedTopic", selectedTopic);
        req.setAttribute("questions", questions);
        req.setAttribute("allTopics", topicDAO.getAllTopics());
        req.setAttribute("selectedType", type);

        req.getRequestDispatcher("/WEB-INF/jsp/student/practice.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String questionIdStr = req.getParameter("questionId");
        String selectedOptionIdStr = req.getParameter("selectedOptionId");
        String textAnswer = req.getParameter("textAnswer");

        if (questionIdStr != null) {
            int questionId = Integer.parseInt(questionIdStr);
            Integer selectedOptId = (selectedOptionIdStr != null && !selectedOptionIdStr.isEmpty()) ? Integer.parseInt(selectedOptionIdStr) : null;

            PracticeService.PracticeResult result = practiceService.submitPracticeQuestion(user, questionId, selectedOptId, textAnswer);

            req.setAttribute("practiceResult", result);
            req.setAttribute("submittedQuestionId", questionId);
        }

        doGet(req, resp);
    }
}
