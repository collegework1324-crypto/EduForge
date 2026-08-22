<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.User" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<User> students = (List<User>) request.getAttribute("students");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Student Accounts Management</h1>
        <p style="color: var(--text-muted);">View registered students, toggle account status (Active/Inactive), or remove accounts.</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<% if (msg != null) { %>
    <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
        ✓ <%= msg %>
    </div>
<% } %>

<div class="card">
    <h3 class="card-title">👥 Registered Students & Performance Overview</h3>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Student Name</th>
                    <th>Email Address</th>
                    <th>Course</th>
                    <th>XP & Level</th>
                    <th>Streak</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <%
                    if (students != null && !students.isEmpty()) {
                        for (User s : students) {
                %>
                    <tr>
                        <td>#<%= s.getId() %></td>
                        <td><strong><%= s.getName() %></strong></td>
                        <td><%= s.getEmail() %></td>
                        <td style="color: var(--text-muted); font-size: 0.85rem;"><%= s.getCourseName() != null ? s.getCourseName() : "N/A" %></td>
                        <td style="color: #38bdf8; font-weight: 700;">Lvl <%= s.getLevel() %> (<%= s.getXp() %> XP)</td>
                        <td>🔥 <%= s.getStreakCount() %> Days</td>
                        <td>
                            <span class="badge-tag <%= "ACTIVE".equalsIgnoreCase(s.getStatus()) ? "badge-easy" : "badge-hard" %>">
                                <%= s.getStatus() %>
                            </span>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin/students?action=toggleStatus&id=<%= s.getId() %>" class="btn btn-secondary btn-sm">
                                <%= "ACTIVE".equalsIgnoreCase(s.getStatus()) ? "Deactivate" : "Activate" %>
                            </a>
                            <a href="${pageContext.request.contextPath}/admin/students?action=delete&id=<%= s.getId() %>" class="btn btn-danger btn-sm" onclick="return confirm('Delete student account permanently?')">Delete</a>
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

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
