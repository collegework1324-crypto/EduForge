<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<%@ page import="com.eduforge.service.PracticeService.PracticeResult" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Topic selectedTopic = (Topic) request.getAttribute("selectedTopic");
    List<Question> questions = (List<Question>) request.getAttribute("questions");
    List<Topic> allTopics = (List<Topic>) request.getAttribute("allTopics");
    String selectedType = (String) request.getAttribute("selectedType");

    PracticeResult practiceResult = (PracticeResult) request.getAttribute("practiceResult");
    Integer submittedQuestionId = (Integer) request.getAttribute("submittedQuestionId");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <a href="${pageContext.request.contextPath}/courses">Courses</a> &gt; 
    <span>Practice Module</span>
</div>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: flex-end;">
    <div>
        <h1 style="font-size: 2.2rem;">
            Practice Questions <%= selectedTopic != null ? "— " + selectedTopic.getTitle() : "" %>
        </h1>
        <p style="color: var(--text-muted);">Solve MCQs, output prediction exercises, faulty code debugging, and programming challenges.</p>
    </div>
</div>

<!-- Type Filter Tabs -->
<div style="display: flex; gap: 10px; margin-bottom: 24px; overflow-x: auto; padding-bottom: 8px;">
    <a href="${pageContext.request.contextPath}/practice<%= selectedTopic != null ? "?topicId=" + selectedTopic.getId() : "" %>" class="btn <%= selectedType == null ? "btn-primary" : "btn-secondary" %> btn-sm">All Types</a>
    <a href="${pageContext.request.contextPath}/practice?type=MCQ<%= selectedTopic != null ? "&topicId=" + selectedTopic.getId() : "" %>" class="btn <%= "MCQ".equalsIgnoreCase(selectedType) ? "btn-primary" : "btn-secondary" %> btn-sm">MCQs</a>
    <a href="${pageContext.request.contextPath}/practice?type=OUTPUT_PREDICTION<%= selectedTopic != null ? "&topicId=" + selectedTopic.getId() : "" %>" class="btn <%= "OUTPUT_PREDICTION".equalsIgnoreCase(selectedType) ? "btn-primary" : "btn-secondary" %> btn-sm">Output Prediction</a>
    <a href="${pageContext.request.contextPath}/practice?type=DEBUGGING<%= selectedTopic != null ? "&topicId=" + selectedTopic.getId() : "" %>" class="btn <%= "DEBUGGING".equalsIgnoreCase(selectedType) ? "btn-primary" : "btn-secondary" %> btn-sm">Debugging</a>
    <a href="${pageContext.request.contextPath}/practice?type=PROGRAMMING<%= selectedTopic != null ? "&topicId=" + selectedTopic.getId() : "" %>" class="btn <%= "PROGRAMMING".equalsIgnoreCase(selectedType) ? "btn-primary" : "btn-secondary" %> btn-sm">Programming</a>
</div>

<!-- Questions Loop -->
<div style="display: flex; flex-direction: column; gap: 24px;">
    <%
        if (questions != null && !questions.isEmpty()) {
            int qNum = 1;
            for (Question q : questions) {
                boolean isSubmitted = (submittedQuestionId != null && submittedQuestionId == q.getId());
    %>
        <div class="card" id="q_<%= q.getId() %>">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px;">
                <div style="display: flex; align-items: center; gap: 10px;">
                    <span class="badge-tag badge-easy">Q<%= qNum++ %> • <%= q.getQuestionType() %></span>
                    <span class="badge-tag <%= "EASY".equalsIgnoreCase(q.getDifficulty()) ? "badge-easy" : "badge-medium" %>"><%= q.getDifficulty() %></span>
                    <span style="font-size: 0.85rem; color: var(--text-muted);"><%= q.getTopicTitle() %></span>
                </div>
            </div>

            <h3 style="font-size: 1.15rem; margin-bottom: 14px; font-weight: 600;"><%= q.getQuestionText() %></h3>

            <% if (q.getCodeSnippet() != null && !q.getCodeSnippet().trim().isEmpty()) { %>
                <pre><code><%= q.getCodeSnippet() %></code></pre>
            <% } %>

            <!-- Feedback Alert if just submitted -->
            <% if (isSubmitted && practiceResult != null) { %>
                <div style="background: <%= practiceResult.isCorrect() ? "var(--success-light)" : "var(--danger-light)" %>; border: 1px solid <%= practiceResult.isCorrect() ? "rgba(16,185,129,0.3)" : "rgba(239,68,68,0.3)" %>; padding: 16px; border-radius: var(--radius-md); margin: 16px 0;">
                    <div style="font-weight: 700; font-size: 1rem; color: <%= practiceResult.isCorrect() ? "var(--success)" : "var(--danger)" %>;">
                        <%= practiceResult.isCorrect() ? "✓ Correct Answer! +15 XP Earned" : "❌ Incorrect Answer" %>
                    </div>
                    <% if (!practiceResult.isCorrect() && practiceResult.getCorrectOptionText() != null && !practiceResult.getCorrectOptionText().isEmpty()) { %>
                        <div style="margin-top: 6px; font-size: 0.9rem; color: var(--text-main);">
                            <strong>Correct Option:</strong> <%= practiceResult.getCorrectOptionText() %>
                        </div>
                    <% } %>
                    <div style="margin-top: 8px; font-size: 0.9rem; color: var(--text-muted);">
                        <strong>Explanation:</strong> <%= practiceResult.getExplanation() %>
                    </div>
                </div>
            <% } %>

            <!-- Submission Form -->
            <form action="${pageContext.request.contextPath}/practice/submit#q_<%= q.getId() %>" method="POST" style="margin-top: 16px;">
                <input type="hidden" name="questionId" value="<%= q.getId() %>">
                <% if (selectedTopic != null) { %>
                    <input type="hidden" name="topicId" value="<%= selectedTopic.getId() %>">
                <% } %>

                <% if ("MCQ".equalsIgnoreCase(q.getQuestionType()) && q.getOptions() != null) { %>
                    <div class="options-grid" style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; margin-bottom: 16px;">
                        <% for (MCQOption opt : q.getOptions()) { %>
                            <label class="option-card" style="background: var(--bg-main); border: 1px solid var(--border-color); padding: 12px 16px; border-radius: var(--radius-md); cursor: pointer; display: flex; align-items: center; gap: 10px; transition: all 0.2s;">
                                <input type="radio" name="selectedOptionId" value="<%= opt.getId() %>" required style="accent-color: var(--primary);">
                                <span style="font-weight: 700; color: var(--primary);"><%= opt.getOptionLabel() %>)</span>
                                <span style="font-size: 0.95rem; color: var(--text-main);"><%= opt.getOptionText() %></span>
                            </label>
                        <% } %>
                    </div>
                <% } else if ("OUTPUT_PREDICTION".equalsIgnoreCase(q.getQuestionType()) || "DEBUGGING".equalsIgnoreCase(q.getQuestionType())) { %>
                    <div class="form-group">
                        <label class="form-label">Enter Output / Corrected Code Answer:</label>
                        <textarea name="textAnswer" class="form-control" rows="2" placeholder="Type your predicted output or error diagnosis..." required></textarea>
                    </div>
                <% } else if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType()) && q.getCodingDetail() != null) { %>
                    <div style="background: var(--bg-main); padding: 16px; border-radius: var(--radius-md); border: 1px solid var(--border-color); margin-bottom: 16px;">
                        <h4 style="color: var(--secondary); margin-bottom: 8px;">Problem Specification:</h4>
                        <p style="font-size: 0.9rem; color: var(--text-muted);"><%= q.getCodingDetail().getProblemStatement() %></p>
                        <div class="grid grid-2" style="gap: 12px; margin-top: 12px; font-size: 0.85rem;">
                            <div><strong>Sample Input:</strong> <code><%= q.getCodingDetail().getSampleInput() %></code></div>
                            <div><strong>Sample Output:</strong> <code><%= q.getCodingDetail().getSampleOutput() %></code></div>
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label">Write Java Solution Code:</label>
                        <textarea name="textAnswer" class="form-control" rows="5" style="font-family: var(--font-code);" placeholder="public class Solution { ... }"></textarea>
                    </div>
                <% } %>

                <button type="submit" class="btn btn-primary btn-sm">Submit Answer →</button>
            </form>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="text-align: center;">
            <p>No practice questions found matching your filter criteria.</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
