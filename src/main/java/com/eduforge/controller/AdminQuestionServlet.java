package com.eduforge.controller;

import com.eduforge.dao.QuestionDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.CodingDetail;
import com.eduforge.model.MCQOption;
import com.eduforge.model.Question;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/questions")
public class AdminQuestionServlet extends HttpServlet {

    private QuestionDAO questionDAO = new QuestionDAO();
    private TopicDAO topicDAO = new TopicDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("delete".equalsIgnoreCase(action) && idStr != null) {
            questionDAO.deleteQuestion(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/questions?msg=Question Deleted");
            return;
        }

        req.setAttribute("questions", questionDAO.getAllQuestions());
        req.setAttribute("topics", topicDAO.getAllTopics());
        req.getRequestDispatcher("/WEB-INF/jsp/admin/questions.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String topicIdStr = req.getParameter("topicId");
        String questionType = req.getParameter("questionType");
        String questionText = req.getParameter("questionText");
        String difficulty = req.getParameter("difficulty");
        String codeSnippet = req.getParameter("codeSnippet");
        String explanation = req.getParameter("explanation");

        Question q = new Question();
        if (topicIdStr != null && !topicIdStr.isEmpty()) q.setTopicId(Integer.parseInt(topicIdStr));
        q.setQuestionType(questionType != null ? questionType : "MCQ");
        q.setQuestionText(questionText != null ? questionText.trim() : "");
        q.setDifficulty(difficulty != null ? difficulty : "EASY");
        q.setCodeSnippet(codeSnippet != null ? codeSnippet.trim() : "");
        q.setExplanation(explanation != null ? explanation.trim() : "");

        if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
            List<MCQOption> options = new ArrayList<>();
            String optA = req.getParameter("optionA");
            String optB = req.getParameter("optionB");
            String optC = req.getParameter("optionC");
            String optD = req.getParameter("optionD");
            String correctLabel = req.getParameter("correctOption");

            options.add(createOpt("A", optA, "A".equalsIgnoreCase(correctLabel)));
            options.add(createOpt("B", optB, "B".equalsIgnoreCase(correctLabel)));
            options.add(createOpt("C", optC, "C".equalsIgnoreCase(correctLabel)));
            options.add(createOpt("D", optD, "D".equalsIgnoreCase(correctLabel)));
            q.setOptions(options);
        } else if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType())) {
            CodingDetail cd = new CodingDetail();
            cd.setProblemStatement(req.getParameter("problemStatement"));
            cd.setInputFormat(req.getParameter("inputFormat"));
            cd.setOutputFormat(req.getParameter("outputFormat"));
            cd.setSampleInput(req.getParameter("sampleInput"));
            cd.setSampleOutput(req.getParameter("sampleOutput"));
            cd.setReferenceSolution(req.getParameter("referenceSolution"));
            cd.setLanguage("Java");
            q.setCodingDetail(cd);
        }

        questionDAO.createQuestion(q);
        resp.sendRedirect(req.getContextPath() + "/admin/questions?msg=Question Added");
    }

    private MCQOption createOpt(String label, String text, boolean isCorrect) {
        MCQOption opt = new MCQOption();
        opt.setOptionLabel(label);
        opt.setOptionText(text != null ? text.trim() : "");
        opt.setCorrect(isCorrect);
        return opt;
    }
}
