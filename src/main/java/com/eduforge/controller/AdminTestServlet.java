package com.eduforge.controller;

import com.eduforge.dao.QuestionDAO;
import com.eduforge.dao.SubjectDAO;
import com.eduforge.dao.TestDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.Test;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/tests")
public class AdminTestServlet extends HttpServlet {

    private TestDAO testDAO = new TestDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private TopicDAO topicDAO = new TopicDAO();
    private QuestionDAO questionDAO = new QuestionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            testDAO.deleteTest(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/tests?msg=Test Deleted");
            return;
        }

        req.setAttribute("tests", testDAO.getAllTests());
        req.setAttribute("subjects", subjectDAO.getAllSubjects());
        req.setAttribute("topics", topicDAO.getAllTopics());
        req.setAttribute("allQuestions", questionDAO.getAllQuestions());

        req.getRequestDispatcher("/WEB-INF/jsp/admin/tests.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String subjectIdStr = req.getParameter("subjectId");
        String topicIdStr = req.getParameter("topicId");
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String testType = req.getParameter("testType");
        String timeLimitStr = req.getParameter("timeLimitMinutes");
        String passingScoreStr = req.getParameter("passingScore");
        String[] qIdsStr = req.getParameterValues("questionIds");

        Test test = new Test();
        if (subjectIdStr != null && !subjectIdStr.isEmpty()) test.setSubjectId(Integer.parseInt(subjectIdStr));
        if (topicIdStr != null && !topicIdStr.isEmpty()) test.setTopicId(Integer.parseInt(topicIdStr));
        test.setTitle(title != null ? title.trim() : "");
        test.setDescription(description != null ? description.trim() : "");
        test.setTestType(testType != null ? testType : "TOPIC_TEST");
        test.setTimeLimitMinutes(timeLimitStr != null && !timeLimitStr.isEmpty() ? Integer.parseInt(timeLimitStr) : 15);
        test.setPassingScore(passingScoreStr != null && !passingScoreStr.isEmpty() ? Integer.parseInt(passingScoreStr) : 60);

        List<Integer> qIds = new ArrayList<>();
        if (qIdsStr != null) {
            for (String qId : qIdsStr) {
                try { qIds.add(Integer.parseInt(qId)); } catch (NumberFormatException ignored) {}
            }
        }

        testDAO.createTest(test, qIds);
        resp.sendRedirect(req.getContextPath() + "/admin/tests?msg=Test Created");
    }
}
