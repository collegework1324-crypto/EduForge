<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Question> questions = (List<Question>) request.getAttribute("questions");
    List<Topic> topics = (List<Topic>) request.getAttribute("topics");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Question Bank Manager</h1>
        <p style="color: var(--text-muted);">Create MCQs, output prediction questions, debugging challenges, and programming problems.</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<% if (msg != null) { %>
    <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
        ✓ <%= msg %>
    </div>
<% } %>

<div class="grid grid-3" style="gap: 30px;">
    <!-- Add Question Form -->
    <div class="card">
        <h3 class="card-title">➕ Create Question</h3>
        <form action="${pageContext.request.contextPath}/admin/questions" method="POST">
            <div class="form-group">
                <label class="form-label">Topic</label>
                <select name="topicId" class="form-control" required>
                    <%
                        if (topics != null) {
                            for (Topic t : topics) {
                    %>
                        <option value="<%= t.getId() %>"><%= t.getTitle() %> (<%= t.getSubjectName() %>)</option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Question Type</label>
                <select name="questionType" class="form-control" required>
                    <option value="MCQ">MCQ (Multiple Choice)</option>
                    <option value="OUTPUT_PREDICTION">Output Prediction</option>
                    <option value="DEBUGGING">Debugging Challenge</option>
                    <option value="PROGRAMMING">Programming Problem</option>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Difficulty</label>
                <select name="difficulty" class="form-control">
                    <option value="EASY">EASY</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="HARD">HARD</option>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Question Text</label>
                <textarea name="questionText" class="form-control" rows="3" required></textarea>
            </div>

            <div class="form-group">
                <label class="form-label">Code Snippet (Optional)</label>
                <textarea name="codeSnippet" class="form-control" rows="3" placeholder="class Test { ... }"></textarea>
            </div>

            <div class="form-group">
                <label class="form-label">Explanation</label>
                <textarea name="explanation" class="form-control" rows="2" required></textarea>
            </div>

            <!-- MCQ Options Section -->
            <div style="background: var(--bg-main); padding: 14px; border-radius: var(--radius-md); margin-bottom: 16px;">
                <label class="form-label" style="color: var(--primary);">MCQ Options & Correct Answer:</label>
                <input type="text" name="optionA" class="form-control" placeholder="Option A" style="margin-bottom: 6px;">
                <input type="text" name="optionB" class="form-control" placeholder="Option B" style="margin-bottom: 6px;">
                <input type="text" name="optionC" class="form-control" placeholder="Option C" style="margin-bottom: 6px;">
                <input type="text" name="optionD" class="form-control" placeholder="Option D" style="margin-bottom: 6px;">
                <label class="form-label" style="margin-top: 6px;">Correct Option Label:</label>
                <select name="correctOption" class="form-control">
                    <option value="A">A</option>
                    <option value="B">B</option>
                    <option value="C">C</option>
                    <option value="D">D</option>
                </select>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Question ✓</button>
        </form>
    </div>

    <!-- Questions Table -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">❓ Question Bank List</h3>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Type</th>
                        <th>Question Text</th>
                        <th>Topic</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (questions != null && !questions.isEmpty()) {
                            for (Question q : questions) {
                    %>
                        <tr>
                            <td>#<%= q.getId() %></td>
                            <td><span class="badge-tag badge-easy"><%= q.getQuestionType() %></span></td>
                            <td><strong><%= q.getQuestionText() %></strong></td>
                            <td style="color: var(--text-muted); font-size: 0.85rem;"><%= q.getTopicTitle() %></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/questions?action=delete&id=<%= q.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Delete question?')">Delete</a>
                            </td>
                        </tr>
                    <%
                            }
                        }
                    %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
