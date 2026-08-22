package com.eduforge.controller;

import com.eduforge.dao.SubjectDAO;
import com.eduforge.dao.TestDAO;
import com.eduforge.model.Test;
import com.eduforge.model.TestAttempt;
import com.eduforge.model.User;
import com.eduforge.service.TestService;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/test", "/test/take", "/test/submit", "/test/result"})
public class TestServlet extends HttpServlet {

    private TestDAO testDAO = new TestDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private TestService testService = new TestService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User user = SessionUtil.getLoggedInUser(req);

        if ("/test".equals(path)) {
            String subjectIdStr = req.getParameter("subjectId");
            List<Test> tests;
            if (subjectIdStr != null && !subjectIdStr.isEmpty()) {
                tests = testDAO.getTestsBySubject(Integer.parseInt(subjectIdStr));
            } else {
                tests = testDAO.getAllTests();
            }
            req.setAttribute("tests", tests);
            req.setAttribute("subjects", subjectDAO.getAllSubjects());
            req.getRequestDispatcher("/WEB-INF/jsp/student/test-list.jsp").forward(req, resp);
        } else if ("/test/take".equals(path)) {
            String testIdStr = req.getParameter("id");
            if (testIdStr != null) {
                int testId = Integer.parseInt(testIdStr);
                Test test = testDAO.getTestById(testId);
                if (test != null) {
                    req.setAttribute("test", test);
                    req.getRequestDispatcher("/WEB-INF/jsp/student/test-take.jsp").forward(req, resp);
                    return;
                }
            }
            resp.sendRedirect(req.getContextPath() + "/test");
        } else if ("/test/result".equals(path)) {
            String attemptIdStr = req.getParameter("attemptId");
            if (attemptIdStr != null) {
                int attemptId = Integer.parseInt(attemptIdStr);
                TestAttempt attempt = testDAO.getAttemptById(attemptId);
                if (attempt != null) {
                    req.setAttribute("attempt", attempt);
                    req.getRequestDispatcher("/WEB-INF/jsp/student/test-result.jsp").forward(req, resp);
                    return;
                }
            }
            resp.sendRedirect(req.getContextPath() + "/test");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User user = SessionUtil.getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("/test/submit".equals(path)) {
            String testIdStr = req.getParameter("testId");
            String timeTakenStr = req.getParameter("timeTakenSeconds");

            if (testIdStr != null) {
                int testId = Integer.parseInt(testIdStr);
                int timeTaken = (timeTakenStr != null && !timeTakenStr.isEmpty()) ? Integer.parseInt(timeTakenStr) : 0;

                Test test = testDAO.getTestById(testId);
                Map<Integer, Integer> selectedOptions = new HashMap<>();

                if (test != null && test.getQuestions() != null) {
                    for (var q : test.getQuestions()) {
                        String paramVal = req.getParameter("q_" + q.getId());
                        if (paramVal != null && !paramVal.isEmpty()) {
                            try {
                                selectedOptions.put(q.getId(), Integer.parseInt(paramVal));
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }

                TestAttempt attempt = testService.evaluateAndRecordTest(user, testId, selectedOptions, timeTaken);
                if (attempt != null) {
                    resp.sendRedirect(req.getContextPath() + "/test/result?attemptId=" + attempt.getId());
                    return;
                }
            }
            resp.sendRedirect(req.getContextPath() + "/test");
        }
    }
}
