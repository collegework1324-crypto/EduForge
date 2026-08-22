<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<StudentProgress> topicProgressList = (List<StudentProgress>) request.getAttribute("topicProgressList");
    List<Topic> weakTopics = (List<Topic>) request.getAttribute("weakTopics");
    List<TestAttempt> testAttempts = (List<TestAttempt>) request.getAttribute("testAttempts");
    List<Badge> badges = (List<Badge>) request.getAttribute("badges");
    Integer totalAttempted = (Integer) request.getAttribute("totalAttempted");
    String overallAccuracy = (String) request.getAttribute("overallAccuracy");
    String levelTitle = (String) request.getAttribute("levelTitle");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Learning Progress & Analytics</span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;">Detailed Learning Analytics</h1>
    <p style="color: var(--text-muted);">Track topic accuracy, test scores, weak area detection, and earned achievement badges.</p>
</div>

<!-- Key Stat Cards -->
<div class="grid grid-3" style="margin-bottom: 30px;">
    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary);">🎯</div>
        <div>
            <div class="stat-val"><%= totalAttempted != null ? totalAttempted : 0 %></div>
            <div class="stat-label">Total Questions Solved</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(16,185,129,0.2); color: var(--success);">📈</div>
        <div>
            <div class="stat-val"><%= overallAccuracy != null ? overallAccuracy : "0.0" %>%</div>
            <div class="stat-label">Overall Accuracy Rate</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon" style="background: rgba(245,158,11,0.2); color: var(--warning);">🏆</div>
        <div>
            <div class="stat-val"><%= levelTitle != null ? levelTitle : "Learner" %></div>
            <div class="stat-label">Gamification Level</div>
        </div>
    </div>
</div>

<!-- Weak Topics & Recommendations -->
<div class="card" style="margin-bottom: 30px;">
    <h3 class="card-title" style="color: var(--warning);">⚠️ Weak Topic Identification</h3>
    <p class="card-desc">Topics where your accuracy falls below 60% are flagged here for mandatory revision.</p>

    <div class="grid grid-2">
        <%
            if (weakTopics != null && !weakTopics.isEmpty()) {
                for (Topic t : weakTopics) {
        %>
            <div style="background: var(--warning-light); border: 1px solid rgba(245,158,11,0.3); border-radius: var(--radius-md); padding: 16px;">
                <div style="font-weight: 700; font-size: 1.1rem; color: #fef08a;"><%= t.getTitle() %></div>
                <div style="font-size: 0.85rem; color: var(--text-muted); margin-top: 4px;">Subject: <%= t.getSubjectName() %></div>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 12px;">
                    <span style="font-weight: 700; color: var(--danger);">Accuracy: <%= String.format("%.1f", t.getUserAccuracy()) %>%</span>
                    <a href="${pageContext.request.contextPath}/practice?topicId=<%= t.getId() %>" class="btn btn-warning btn-sm" style="background: var(--warning); color: #000; font-weight: 700;">Practice 10 Questions</a>
                </div>
            </div>
        <%
                }
            } else {
        %>
            <p style="grid-column: 1 / -1; color: var(--success); font-weight: 600;">✓ Excellent performance! No weak topics detected at this time.</p>
        <%
            }
        %>
    </div>
</div>

<!-- Topic Progress Table -->
<div class="card" style="margin-bottom: 30px;">
    <h3 class="card-title">📖 Topic Completion Matrix</h3>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Topic Title</th>
                    <th>Subject</th>
                    <th>Read Status</th>
                    <th>Attempted</th>
                    <th>Correct</th>
                    <th>Accuracy</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <%
                    if (topicProgressList != null && !topicProgressList.isEmpty()) {
                        for (StudentProgress sp : topicProgressList) {
                %>
                    <tr>
                        <td><strong><%= sp.getTopicTitle() %></strong></td>
                        <td style="color: var(--text-muted);"><%= sp.getSubjectName() %></td>
                        <td>
                            <span class="badge-tag <%= sp.isRead() ? "badge-easy" : "badge-medium" %>">
                                <%= sp.isRead() ? "Read" : "Unread" %>
                            </span>
                        </td>
                        <td><%= sp.getQuestionsAttempted() %></td>
                        <td><%= sp.getCorrectCount() %></td>
                        <td style="font-weight: 700; color: <%= sp.getAccuracy() >= 70.0 ? "var(--success)" : "var(--danger)" %>;">
                            <%= String.format("%.1f", sp.getAccuracy()) %>%
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/practice?topicId=<%= sp.getTopicId() %>" class="btn btn-secondary btn-sm">Practice</a>
                        </td>
                    </tr>
                <%
                        }
                    } else {
                %>
                    <tr>
                        <td colspan="7" style="text-align: center; color: var(--text-muted);">No topic progress recorded yet. Start reading and practicing!</td>
                    </tr>
                <%
                    }
                %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
