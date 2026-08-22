<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Test> tests = (List<Test>) request.getAttribute("tests");
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
    List<Question> allQuestions = (List<Question>) request.getAttribute("allQuestions");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Test Manager</h1>
        <p style="color: var(--text-muted);">Configure topic and subject evaluation tests and assign question pools.</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<% if (msg != null) { %>
    <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
        ✓ <%= msg %>
    </div>
<% } %>

<div class="grid grid-3" style="gap: 30px;">
    <!-- Create Test Form -->
    <div class="card">
        <h3 class="card-title">➕ Create Test</h3>
        <form action="${pageContext.request.contextPath}/admin/tests" method="POST">
            <div class="form-group">
                <label class="form-label">Subject</label>
                <select name="subjectId" class="form-control" required>
                    <%
                        if (subjects != null) {
                            for (Subject sub : subjects) {
                    %>
                        <option value="<%= sub.getId() %>"><%= sub.getName() %></option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Test Type</label>
                <select name="testType" class="form-control" required>
                    <option value="TOPIC_TEST">TOPIC TEST</option>
                    <option value="SUBJECT_TEST">SUBJECT TEST</option>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Test Title</label>
                <input type="text" name="title" class="form-control" placeholder="e.g. Data Structures Midterm Test" required>
            </div>

            <div class="form-group">
                <label class="form-label">Description</label>
                <textarea name="description" class="form-control" rows="2"></textarea>
            </div>

            <div class="grid grid-2" style="gap: 10px;">
                <div class="form-group">
                    <label class="form-label">Time Limit (Mins)</label>
                    <input type="number" name="timeLimitMinutes" class="form-control" value="15">
                </div>
                <div class="form-group">
                    <label class="form-label">Passing Score %</label>
                    <input type="number" name="passingScore" class="form-control" value="60">
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">Select Questions to Include:</label>
                <div style="max-height: 160px; overflow-y: auto; background: var(--bg-main); padding: 10px; border-radius: var(--radius-sm); border: 1px solid var(--border-color);">
                    <%
                        if (allQuestions != null) {
                            for (Question q : allQuestions) {
                    %>
                        <label style="display: block; font-size: 0.85rem; margin-bottom: 6px; cursor: pointer;">
                            <input type="checkbox" name="questionIds" value="<%= q.getId() %>" checked>
                            #<%= q.getId() %>: <%= q.getQuestionText() %>
                        </label>
                    <%
                            }
                        }
                    %>
                </div>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Test ✓</button>
        </form>
    </div>

    <!-- Active Tests Table -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">📝 Active Tests List</h3>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Title</th>
                        <th>Type</th>
                        <th>Subject</th>
                        <th>Time</th>
                        <th>Pass Score</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (tests != null && !tests.isEmpty()) {
                            for (Test t : tests) {
                    %>
                        <tr>
                            <td><strong><%= t.getTitle() %></strong></td>
                            <td><span class="badge-tag badge-easy"><%= t.getTestType() %></span></td>
                            <td style="color: var(--text-muted); font-size: 0.85rem;"><%= t.getSubjectName() %></td>
                            <td>⏱️ <%= t.getTimeLimitMinutes() %> Mins</td>
                            <td><%= t.getPassingScore() %>%</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/tests?action=delete&id=<%= t.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Delete test?')">Delete</a>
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
