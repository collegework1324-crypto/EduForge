<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Topic" %>
<%@ page import="com.eduforge.model.Subject" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Topic> topics = (List<Topic>) request.getAttribute("topics");
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Topic Management</h1>
        <p style="color: var(--text-muted);">Manage educational topics under subjects.</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<% if (msg != null) { %>
    <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
        ✓ <%= msg %>
    </div>
<% } %>

<div class="grid grid-3" style="gap: 30px;">
    <!-- Add Form -->
    <div class="card">
        <h3 class="card-title">➕ Add Topic</h3>
        <form action="${pageContext.request.contextPath}/admin/topics" method="POST">
            <div class="form-group">
                <label class="form-label">Subject</label>
                <select name="subjectId" class="form-control" required>
                    <%
                        if (subjects != null) {
                            for (Subject sub : subjects) {
                    %>
                        <option value="<%= sub.getId() %>"><%= sub.getName() %> (<%= sub.getCode() %>)</option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Topic Title</label>
                <input type="text" name="title" class="form-control" placeholder="e.g. Graph Traversal Algorithms" required>
            </div>

            <div class="form-group">
                <label class="form-label">Topic Order</label>
                <input type="number" name="topicOrder" class="form-control" value="1">
            </div>

            <div class="form-group">
                <label class="form-label">Description</label>
                <textarea name="description" class="form-control" rows="3"></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Topic ✓</button>
        </form>
    </div>

    <!-- Topics Table -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">📌 Active Topics List</h3>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Order</th>
                        <th>Topic Title</th>
                        <th>Subject</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (topics != null && !topics.isEmpty()) {
                            for (Topic t : topics) {
                    %>
                        <tr>
                            <td>#<%= t.getTopicOrder() %></td>
                            <td><strong><%= t.getTitle() %></strong></td>
                            <td style="color: var(--text-muted); font-size: 0.85rem;"><%= t.getSubjectName() %></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/content?topicId=<%= t.getId() %>" class="btn btn-secondary btn-sm">Edit Content</a>
                                <a href="${pageContext.request.contextPath}/admin/topics?action=delete&id=<%= t.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Delete topic?')">Delete</a>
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
