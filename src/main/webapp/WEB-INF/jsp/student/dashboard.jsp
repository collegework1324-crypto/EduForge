<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<%@ page import="com.eduforge.service.RecommendationService.RecommendationItem" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    User user = (User) session.getAttribute("LOGGED_IN_USER");
    String levelTitle = (String) request.getAttribute("levelTitle");
    Integer questionsAttempted = (Integer) request.getAttribute("questionsAttempted");
    String overallAccuracy = (String) request.getAttribute("overallAccuracy");
    Integer testsCompleted = (Integer) request.getAttribute("testsCompleted");
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
    List<Topic> weakTopics = (List<Topic>) request.getAttribute("weakTopics");
    List<RecommendationItem> recommendations = (List<RecommendationItem>) request.getAttribute("recommendations");
    List<ActivityLog> recentActivities = (List<ActivityLog>) request.getAttribute("recentActivities");
%>

<!-- Welcome Banner -->
<div style="background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(59, 130, 246, 0.15)); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px); border: 1px solid rgba(139, 92, 246, 0.35); border-radius: var(--radius-lg); padding: 32px; margin-bottom: 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: var(--shadow-glow);">
    <div>
        <span class="badge-tag" style="background: rgba(139, 92, 246, 0.25); color: #22d3ee; border: 1px solid rgba(34, 211, 238, 0.3); font-weight: 700;">⚡ Student Learning Portal</span>
        <h1 style="font-size: 2.2rem; margin-top: 8px;">Welcome back, <%= user != null ? user.getName() : "Student" %>! 👋</h1>
        <p style="color: #cbd5e1; font-size: 1rem; margin-top: 4px;">
            <span style="background: rgba(168, 85, 247, 0.2); color: #a855f7; padding: 2px 10px; border-radius: var(--radius-full); font-weight: 700; border: 1px solid rgba(168, 85, 247, 0.3);">Level <%= user != null ? user.getLevel() : 1 %> (<%= levelTitle %>)</span> • 
            <span style="color: #f59e0b; font-weight: 700;">🔥 <%= user != null ? user.getStreakCount() : 1 %> Day Streak</span> • 
            <span style="color: #22d3ee; font-weight: 700;">✨ <%= user != null ? user.getXp() : 0 %> XP</span>
        </p>

        <%
            int userXp = user != null ? user.getXp() : 0;
            int currentLvl = user != null ? user.getLevel() : 1;
            int nextLvlTarget = currentLvl * 100;
            int xpPct = userXp % 100;
        %>
        <div style="margin-top: 10px; max-width: 380px;">
            <div style="display: flex; justify-content: space-between; font-size: 0.8rem; color: #a5b4fc; font-weight: 600; margin-bottom: 4px;">
                <span>Level <%= currentLvl %> Progression</span>
                <span><%= userXp %> / <%= nextLvlTarget %> XP</span>
            </div>
            <div class="progress-bar-container" style="height: 6px; background: rgba(0,0,0,0.4);">
                <div class="progress-bar-fill" style="width: <%= xpPct %>%;"></div>
            </div>
        </div>
    </div>
    <div style="text-align: right;">
        <a href="${pageContext.request.contextPath}/quick-study" class="btn btn-primary">⚡ Quick Study Mode</a>
    </div>
</div>

<!-- Stats Grid -->
<div class="grid grid-4" style="margin-bottom: 36px;">
    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary);">📚</div>
        <div>
            <div class="stat-val"><%= user != null && user.getCourseName() != null ? user.getCourseName() : "B.Tech" %></div>
            <div class="stat-label">Course Enrolled</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(6,182,212,0.2); color: var(--secondary);">🎯</div>
        <div>
            <div class="stat-val"><%= questionsAttempted != null ? questionsAttempted : 0 %></div>
            <div class="stat-label">Questions Attempted</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(16,185,129,0.2); color: var(--success);">📈</div>
        <div>
            <div class="stat-val"><%= overallAccuracy != null ? overallAccuracy : "0.0" %>%</div>
            <div class="stat-label">Overall Accuracy</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(245,158,11,0.2); color: var(--warning);">📝</div>
        <div>
            <div class="stat-val"><%= testsCompleted != null ? testsCompleted : 0 %></div>
            <div class="stat-label">Tests Completed</div>
        </div>
    </div>
</div>

<div class="grid grid-2" style="gap: 30px; margin-bottom: 36px;">
    <!-- Subject Progress Section -->
    <div class="card">
        <h3 class="card-title" style="display: flex; align-items: center; gap: 8px;">
            📊 Subject Mastery Progress
        </h3>
        <p class="card-desc">Track your topic completion percentage across subjects.</p>

        <%
            if (subjects != null && !subjects.isEmpty()) {
                for (Subject sub : subjects) {
                    int pct = (int) sub.getProgressPercentage();
        %>
            <div style="margin-bottom: 20px;">
                <div style="display: flex; justify-content: space-between; font-weight: 600; font-size: 0.95rem; margin-bottom: 6px;">
                    <span><%= sub.getName() %></span>
                    <span style="color: var(--secondary);"><%= pct %>%</span>
                </div>
                <div class="progress-bar-container">
                    <div class="progress-bar-fill" style="width: <%= pct %>%;"></div>
                </div>
            </div>
        <%
                }
            }
        %>
    </div>

    <!-- Recommendations & Weak Topics Section -->
    <div class="card">
        <h3 class="card-title" style="display: flex; align-items: center; gap: 8px; color: var(--warning);">
            ⚠️ Weak Topics & Recommendations
        </h3>
        <p class="card-desc">Automatically identified topics requiring extra practice based on your accuracy.</p>

        <%
            if (weakTopics != null && !weakTopics.isEmpty()) {
                for (Topic t : weakTopics) {
        %>
            <div style="background: var(--warning-light); border: 1px solid rgba(245,158,11,0.3); border-radius: var(--radius-md); padding: 14px; margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <h4 style="font-size: 1rem; color: #fef08a;"><%= t.getTitle() %></h4>
                    <span style="font-size: 0.85rem; color: var(--text-muted);"><%= t.getSubjectName() %> • Accuracy: <%= String.format("%.1f", t.getUserAccuracy()) %>%</span>
                </div>
                <a href="${pageContext.request.contextPath}/practice?topicId=<%= t.getId() %>" class="btn btn-warning btn-sm" style="background: var(--warning); color: #000; font-weight: 700;">Practice Now</a>
            </div>
        <%
                }
            } else {
        %>
            <div style="background: var(--success-light); border: 1px solid rgba(16,185,129,0.3); border-radius: var(--radius-md); padding: 14px; margin-bottom: 16px; color: var(--success); font-size: 0.9rem;">
                ✓ No weak topics detected! Your overall accuracy across all attempted topics is solid.
            </div>
        <%
            }
        %>

        <!-- Java Recommendation Box -->
        <%
            if (recommendations != null && !recommendations.isEmpty()) {
                for (RecommendationItem rec : recommendations) {
        %>
            <div style="background: var(--primary-light); border: 1px solid rgba(99,102,241,0.3); border-radius: var(--radius-md); padding: 14px; margin-top: 14px; display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <span style="font-size: 0.75rem; font-weight: 700; color: var(--primary); text-transform: uppercase;">Smart Recommendation</span>
                    <p style="font-size: 0.9rem; margin-top: 2px; color: var(--text-main);"><%= rec.getRecommendationMessage() %></p>
                </div>
                <a href="${pageContext.request.contextPath}/<%= rec.getActionUrl() %>" class="btn btn-primary btn-sm">Start</a>
            </div>
        <%
                }
            }
        %>
    </div>
</div>

<!-- Recent Activity Log -->
<div class="card">
    <h3 class="card-title">🕒 Recent Learning Activity</h3>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Activity Type</th>
                    <th>Description</th>
                    <th>XP Earned</th>
                    <th>Date & Time</th>
                </tr>
            </thead>
            <tbody>
                <%
                    if (recentActivities != null && !recentActivities.isEmpty()) {
                        for (ActivityLog log : recentActivities) {
                %>
                    <tr>
                        <td><span class="badge-tag badge-easy"><%= log.getActivityType() %></span></td>
                        <td><%= log.getActivityDescription() %></td>
                        <td style="color: #38bdf8; font-weight: 700;">+<%= log.getXpGained() %> XP</td>
                        <td style="color: var(--text-muted); font-size: 0.85rem;"><%= log.getCreatedAt() %></td>
                    </tr>
                <%
                        }
                    } else {
                %>
                    <tr>
                        <td colspan="4" style="text-align: center; color: var(--text-muted);">No activity recorded yet. Start practicing!</td>
                    </tr>
                <%
                    }
                %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
