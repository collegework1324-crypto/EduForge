package com.eduforge.controller;

import com.eduforge.dao.ContentDAO;
import com.eduforge.dao.TopicDAO;
import com.eduforge.model.*;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/content")
public class AdminContentServlet extends HttpServlet {

    private ContentDAO contentDAO = new ContentDAO();
    private TopicDAO topicDAO = new TopicDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String topicIdStr = req.getParameter("topicId");
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        if ("deleteDef".equals(action) && idStr != null) {
            contentDAO.deleteDefinition(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/content?topicId=" + topicIdStr);
            return;
        } else if ("deleteEx".equals(action) && idStr != null) {
            contentDAO.deleteExample(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/content?topicId=" + topicIdStr);
            return;
        } else if ("deleteFormula".equals(action) && idStr != null) {
            contentDAO.deleteFormula(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/content?topicId=" + topicIdStr);
            return;
        } else if ("deletePoint".equals(action) && idStr != null) {
            contentDAO.deleteImportantPoint(Integer.parseInt(idStr));
            resp.sendRedirect(req.getContextPath() + "/admin/content?topicId=" + topicIdStr);
            return;
        }

        req.setAttribute("topics", topicDAO.getAllTopics());

        if (topicIdStr != null && !topicIdStr.isEmpty()) {
            int topicId = Integer.parseInt(topicIdStr);
            req.setAttribute("selectedTopic", topicDAO.getTopicById(topicId));
            req.setAttribute("content", contentDAO.getContentByTopic(topicId));
        }

        req.getRequestDispatcher("/WEB-INF/jsp/admin/content.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String formType = req.getParameter("formType");
        String topicIdStr = req.getParameter("topicId");
        if (topicIdStr == null || topicIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/content");
            return;
        }

        int topicId = Integer.parseInt(topicIdStr);

        if ("mainContent".equals(formType)) {
            String concept = req.getParameter("conceptExplanation");
            String simple = req.getParameter("simpleExplanation");
            String summary = req.getParameter("summary");

            LearningContent lc = new LearningContent();
            lc.setTopicId(topicId);
            lc.setConceptExplanation(concept != null ? concept.trim() : "");
            lc.setSimpleExplanation(simple != null ? simple.trim() : "");
            lc.setSummary(summary != null ? summary.trim() : "");

            contentDAO.saveOrUpdateContent(lc);
        } else if ("addDefinition".equals(formType)) {
            String term = req.getParameter("term");
            String definition = req.getParameter("definition");
            String importance = req.getParameter("importance");

            Definition d = new Definition();
            d.setTopicId(topicId);
            d.setTerm(term != null ? term.trim() : "");
            d.setDefinition(definition != null ? definition.trim() : "");
            d.setImportance(importance != null ? importance : "HIGH");
            contentDAO.addDefinition(d);
        } else if ("addExample".equals(formType)) {
            String title = req.getParameter("title");
            String codeOrText = req.getParameter("codeOrText");
            String explanation = req.getParameter("explanation");
            String language = req.getParameter("language");

            Example ex = new Example();
            ex.setTopicId(topicId);
            ex.setTitle(title != null ? title.trim() : "");
            ex.setCodeOrText(codeOrText != null ? codeOrText.trim() : "");
            ex.setExplanation(explanation != null ? explanation.trim() : "");
            ex.setLanguage(language != null ? language : "Java");
            contentDAO.addExample(ex);
        } else if ("addFormula".equals(formType)) {
            String title = req.getParameter("title");
            String formulaText = req.getParameter("formulaText");
            String explanation = req.getParameter("explanation");

            Formula f = new Formula();
            f.setTopicId(topicId);
            f.setTitle(title != null ? title.trim() : "");
            f.setFormulaText(formulaText != null ? formulaText.trim() : "");
            f.setExplanation(explanation != null ? explanation.trim() : "");
            contentDAO.addFormula(f);
        } else if ("addPoint".equals(formType)) {
            String pointText = req.getParameter("pointText");
            String orderStr = req.getParameter("pointOrder");

            ImportantPoint p = new ImportantPoint();
            p.setTopicId(topicId);
            p.setPointText(pointText != null ? pointText.trim() : "");
            p.setPointOrder(orderStr != null && !orderStr.isEmpty() ? Integer.parseInt(orderStr) : 1);
            contentDAO.addImportantPoint(p);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/content?topicId=" + topicId + "&msg=Content Saved");
    }
}
