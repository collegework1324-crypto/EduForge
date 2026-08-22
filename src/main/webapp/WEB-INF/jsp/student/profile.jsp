<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    User user = (User) request.getAttribute("user");
    List<Badge> earnedBadges = (List<Badge>) request.getAttribute("earnedBadges");
    Integer questionsAttempted = (Integer) request.getAttribute("questionsAttempted");
    String accuracy = (String) request.getAttribute("accuracy");
    String levelTitle = (String) request.getAttribute("levelTitle");
    List<Course> courses = (List<Course>) request.getAttribute("courses");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Student Profile</span>
</div>

<div class="grid grid-3" style="gap: 30px; margin-bottom: 30px;">
    <!-- Profile Overview Card -->
    <div class="card" style="text-align: center;">
        <div style="width: 80px; height: 80px; border-radius: 50%; background: linear-gradient(135deg, var(--primary), var(--secondary)); color: #fff; font-size: 2.2rem; font-weight: 800; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">
            <%= user != null && user.getName() != null && !user.getName().isEmpty() ? user.getName().substring(0, 1) : "S" %>
        </div>
        <h2 style="font-size: 1.5rem;"><%= user != null ? user.getName() : "Student" %></h2>
        <p style="color: var(--text-muted); font-size: 0.9rem; margin-bottom: 12px;"><%= user != null ? user.getEmail() : "" %></p>
        <span class="badge-tag badge-easy" style="background: var(--primary-light); color: var(--primary); font-size: 0.85rem;">
            Level <%= user != null ? user.getLevel() : 1 %> • <%= levelTitle %>
        </span>

        <div style="border-top: 1px solid var(--border-color); margin-top: 20px; padding-top: 16px; text-align: left; font-size: 0.9rem;">
            <div style="margin-bottom: 8px;"><strong>Course:</strong> <%= user != null && user.getCourseName() != null ? user.getCourseName() : "B.Tech" %></div>
            <div style="margin-bottom: 8px;"><strong>Streak:</strong> 🔥 <%= user != null ? user.getStreakCount() : 1 %> Active Days</div>
            <div style="margin-bottom: 8px;"><strong>Total XP:</strong> ✨ <%= user != null ? user.getXp() : 0 %> XP</div>
            <div><strong>Member Since:</strong> <%= user != null ? user.getCreatedAt() : "" %></div>
        </div>
    </div>

    <!-- Achievements & Badges Grid -->
    <div class="card" style="grid-column: span 2;">
        <h3 class="card-title">🏆 Earned Badges & Achievements</h3>
        <p class="card-desc">Unlock badges by solving questions, passing tests, and maintaining active streaks.</p>

        <div class="grid grid-3" style="gap: 16px;">
            <%
                if (earnedBadges != null && !earnedBadges.isEmpty()) {
                    for (Badge b : earnedBadges) {
            %>
                <div style="background: var(--primary-light); border: 1px solid rgba(99,102,241,0.3); padding: 14px; border-radius: var(--radius-md); text-align: center;">
                    <div style="font-size: 1.8rem; margin-bottom: 4px;">🥇</div>
                    <div style="font-weight: 700; font-size: 0.95rem; color: var(--text-main);"><%= b.getTitle() %></div>
                    <div style="font-size: 0.8rem; color: var(--text-muted); margin-top: 4px;"><%= b.getDescription() %></div>
                </div>
            <%
                    }
                } else {
            %>
                <p style="grid-column: 1 / -1; color: var(--text-muted);">No badges earned yet. Complete your first practice quiz to unlock your First Step badge!</p>
            <%
                }
            %>
        </div>
    </div>
</div>

<!-- Edit Profile Form -->
<div class="card">
    <h3 class="card-title">✏️ Update Profile Details</h3>
    <form action="${pageContext.request.contextPath}/profile" method="POST" style="margin-top: 16px;">
        <div class="grid grid-2" style="gap: 16px;">
            <div class="form-group">
                <label class="form-label" for="name">Full Name</label>
                <input type="text" id="name" name="name" class="form-control" value="<%= user != null ? user.getName() : "" %>" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="courseId">Academic Course</label>
                <select id="courseId" name="courseId" class="form-control">
                    <%
                        if (courses != null) {
                            for (Course c : courses) {
                    %>
                        <option value="<%= c.getId() %>" <%= user != null && user.getCourseId() != null && user.getCourseId() == c.getId() ? "selected" : "" %>><%= c.getName() %></option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>
        </div>

        <button type="submit" class="btn btn-primary" style="margin-top: 10px;">Save Profile Updates ✓</button>
    </form>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
