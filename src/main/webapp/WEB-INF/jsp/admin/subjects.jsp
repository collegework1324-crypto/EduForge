<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Subject" %>
<%@ page import="com.eduforge.model.Course" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
    List<Course> courses = (List<Course>) request.getAttribute("courses");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Subject Management</h1>
        <p style="color: var(--text-muted);">Manage subjects, course assignments, and topic counts.</p>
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
        <h3 class="card-title">➕ Add New Subject</h3>
        <form action="${pageContext.request.contextPath}/admin/subjects" method="POST">
            <div class="form-group">
                <label class="form-label">Semester ID</label>
                <select name="semesterId" class="form-control" required>
                    <option value="2">Semester 2 (B.Tech / BCA)</option>
                    <option value="1">Semester 1</option>
                    <option value="3">Semester 3</option>
                    <option value="4">Semester 4</option>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">Subject Code</label>
                <input type="text" name="code" class="form-control" placeholder="e.g. CS201" required>
            </div>

            <div class="form-group">
                <label class="form-label">Subject Name</label>
                <input type="text" name="name" class="form-control" placeholder="e.g. Operating Systems" required>
            </div>

            <div class="form-group">
                <label class="form-label">Description</label>
                <textarea name="description" class="form-control" rows="3"></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Subject ✓</button>
        </form>
    </div>

    <!-- Subjects Table -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">📖 Active Subjects List</h3>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Subject Name</th>
                        <th>Course / Sem</th>
                        <th>Topics</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (subjects != null && !subjects.isEmpty()) {
                            for (Subject s : subjects) {
                    %>
                        <tr>
                            <td><span class="badge-tag badge-easy"><%= s.getCode() %></span></td>
                            <td><strong><%= s.getName() %></strong></td>
                            <td style="color: var(--text-muted); font-size: 0.85rem;"><%= s.getCourseName() %> • <%= s.getSemesterName() %></td>
                            <td><%= s.getTopicCount() %></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/subjects?action=delete&id=<%= s.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Delete this subject?')">Delete</a>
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
