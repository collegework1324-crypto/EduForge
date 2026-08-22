<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Course" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<div style="max-width: 520px; margin: 40px auto; background: var(--bg-card); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px); border: 1px solid var(--border-color-glow); padding: 36px; border-radius: var(--radius-lg); box-shadow: var(--shadow-glow);">
    <div style="text-align: center; margin-bottom: 28px;">
        <span class="logo-badge" style="font-size: 1.2rem; padding: 6px 14px;">EF</span>
        <h2 style="font-size: 1.8rem; margin-top: 12px;">Create Student Account</h2>
        <p style="color: var(--text-muted); font-size: 0.9rem;">Join EduForge to start learning, practicing, and tracking your progress</p>
    </div>

    <% if (request.getAttribute("errorMessage") != null) { %>
        <div style="background: var(--danger-light); color: var(--danger); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px; border: 1px solid rgba(239,68,68,0.3);">
            ⚠️ <%= request.getAttribute("errorMessage") %>
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/register" method="POST">
        <div class="form-group">
            <label class="form-label" for="name">Full Name</label>
            <input type="text" id="name" name="name" class="form-control" placeholder="e.g. Atharva Sharma" required>
        </div>

        <div class="form-group">
            <label class="form-label" for="email">Email Address</label>
            <input type="email" id="email" name="email" class="form-control" placeholder="student@college.edu" required>
        </div>

        <div class="grid grid-2" style="gap: 16px;">
            <div class="form-group">
                <label class="form-label" for="courseId">Academic Course</label>
                <select id="courseId" name="courseId" class="form-control">
                    <option value="">-- Select Course --</option>
                    <%
                        List<Course> courses = (List<Course>) request.getAttribute("courses");
                        if (courses != null) {
                            for (Course c : courses) {
                    %>
                        <option value="<%= c.getId() %>"><%= c.getName() %></option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label" for="semesterId">Semester / Year</label>
                <select id="semesterId" name="semesterId" class="form-control">
                    <option value="">-- Select Semester --</option>
                    <option value="1">Semester 1</option>
                    <option value="2">Semester 2</option>
                    <option value="3">Semester 3</option>
                    <option value="4">Semester 4</option>
                </select>
            </div>
        </div>

        <div class="grid grid-2" style="gap: 16px;">
            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="confirmPassword">Confirm Password</label>
                <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" placeholder="••••••••" required>
            </div>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; margin-top: 10px;">
            Complete Registration →
        </button>
    </form>

    <div style="text-align: center; margin-top: 20px; font-size: 0.9rem; color: var(--text-muted);">
        Already have an account? <a href="${pageContext.request.contextPath}/login">Login here</a>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
