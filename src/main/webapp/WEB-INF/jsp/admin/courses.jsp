<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Course" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Course> courses = (List<Course>) request.getAttribute("courses");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Course Management</h1>
        <p style="color: var(--text-muted);">Add, edit, or remove academic degree courses (B.Tech, BCA, MCA, etc.).</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<% if (msg != null) { %>
    <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
        ✓ <%= msg %>
    </div>
<% } %>

<div class="grid grid-3" style="gap: 30px;">
    <!-- Add/Edit Form -->
    <div class="card">
        <h3 class="card-title">➕ Add New Course</h3>
        <form action="${pageContext.request.contextPath}/admin/courses" method="POST">
            <div class="form-group">
                <label class="form-label">Course Code</label>
                <input type="text" name="code" class="form-control" placeholder="e.g. BTECH" required>
            </div>

            <div class="form-group">
                <label class="form-label">Course Full Name</label>
                <input type="text" name="name" class="form-control" placeholder="e.g. B.Tech Computer Science" required>
            </div>

            <div class="form-group">
                <label class="form-label">Description</label>
                <textarea name="description" class="form-control" rows="3" placeholder="Brief course description..."></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Create Course ✓</button>
        </form>
    </div>

    <!-- Courses Table -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">📚 Active Courses List</h3>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Name</th>
                        <th>Semesters</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (courses != null && !courses.isEmpty()) {
                            for (Course c : courses) {
                    %>
                        <tr>
                            <td><span class="badge-tag badge-easy"><%= c.getCode() %></span></td>
                            <td><strong><%= c.getName() %></strong></td>
                            <td><%= c.getSemesterCount() %></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/courses?action=delete&id=<%= c.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Are you sure you want to delete this course?')">Delete</a>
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
