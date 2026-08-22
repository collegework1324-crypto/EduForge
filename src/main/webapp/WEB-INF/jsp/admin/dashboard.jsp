<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.User" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Integer totalStudents = (Integer) request.getAttribute("totalStudents");
    Integer totalCourses = (Integer) request.getAttribute("totalCourses");
    Integer totalSubjects = (Integer) request.getAttribute("totalSubjects");
    Integer totalTopics = (Integer) request.getAttribute("totalTopics");
    Integer totalQuestions = (Integer) request.getAttribute("totalQuestions");
    Integer totalTests = (Integer) request.getAttribute("totalTests");
    List<User> recentStudents = (List<User>) request.getAttribute("recentStudents");
%>

<div style="background: linear-gradient(135deg, #1e1b4b, #311b92); border: 1px solid rgba(99,102,241,0.4); border-radius: var(--radius-lg); padding: 28px; margin-bottom: 30px;">
    <span class="badge-tag badge-easy" style="background: rgba(255,255,255,0.15); color: #fff;">Admin Control Panel</span>
    <h1 style="font-size: 2.2rem; margin-top: 6px;">EduForge Administrator Dashboard</h1>
    <p style="color: #cbd5e1; font-size: 0.95rem;">Manage courses, subjects, topics, learning content, practice questions, tests, and student accounts.</p>
</div>

<!-- Admin Quick Action Bar -->
<div style="display: flex; gap: 12px; margin-bottom: 30px; flex-wrap: wrap;">
    <a href="${pageContext.request.contextPath}/admin/courses" class="btn btn-primary btn-sm">📚 Manage Courses</a>
    <a href="${pageContext.request.contextPath}/admin/subjects" class="btn btn-secondary btn-sm">📖 Manage Subjects</a>
    <a href="${pageContext.request.contextPath}/admin/topics" class="btn btn-secondary btn-sm">📌 Manage Topics</a>
    <a href="${pageContext.request.contextPath}/admin/content" class="btn btn-secondary btn-sm">📝 Manage Content</a>
    <a href="${pageContext.request.contextPath}/admin/questions" class="btn btn-secondary btn-sm">🎯 Question Bank</a>
    <a href="${pageContext.request.contextPath}/admin/tests" class="btn btn-secondary btn-sm">📝 Test Manager</a>
    <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary btn-sm">👥 Student Accounts</a>
</div>

<!-- Overview Stats Grid -->
<div class="grid grid-3" style="margin-bottom: 36px;">
    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary);">👥</div>
        <div>
            <div class="stat-val"><%= totalStudents != null ? totalStudents : 0 %></div>
            <div class="stat-label">Total Registered Students</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(6,182,212,0.2); color: var(--secondary);">🎓</div>
        <div>
            <div class="stat-val"><%= totalCourses != null ? totalCourses : 0 %></div>
            <div class="stat-label">Active Academic Courses</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(16,185,129,0.2); color: var(--success);">📚</div>
        <div>
            <div class="stat-val"><%= totalSubjects != null ? totalSubjects : 0 %></div>
            <div class="stat-label">Total Subjects</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(245,158,11,0.2); color: var(--warning);">📌</div>
        <div>
            <div class="stat-val"><%= totalTopics != null ? totalTopics : 0 %></div>
            <div class="stat-label">Learning Topics</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(239,68,68,0.2); color: var(--danger);">❓</div>
        <div>
            <div class="stat-val"><%= totalQuestions != null ? totalQuestions : 0 %></div>
            <div class="stat-label">Total Practice Questions</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary);">📝</div>
        <div>
            <div class="stat-val"><%= totalTests != null ? totalTests : 0 %></div>
            <div class="stat-label">Evaluation Tests</div>
        </div>
    </div>
</div>

<!-- Student Management Overview -->
<div class="card">
    <h3 class="card-title">👥 Registered Students List</h3>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Student Name</th>
                    <th>Email Address</th>
                    <th>Role</th>
                    <th>XP Points</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <%
                    if (recentStudents != null && !recentStudents.isEmpty()) {
                        for (User u : recentStudents) {
                %>
                    <tr>
                        <td>#<%= u.getId() %></td>
                        <td><strong><%= u.getName() %></strong></td>
                        <td><%= u.getEmail() %></td>
                        <td><span class="badge-tag badge-easy"><%= u.getRole() %></span></td>
                        <td style="color: #38bdf8; font-weight: 700;"><%= u.getXp() %> XP</td>
                        <td>
                            <span class="badge-tag <%= "ACTIVE".equalsIgnoreCase(u.getStatus()) ? "badge-easy" : "badge-hard" %>">
                                <%= u.getStatus() %>
                            </span>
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
