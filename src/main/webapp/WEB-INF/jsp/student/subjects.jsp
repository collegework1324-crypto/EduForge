<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Semester" %>
<%@ page import="com.eduforge.model.Subject" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Semester semester = (Semester) request.getAttribute("semester");
    List<Subject> subjects = (List<Subject>) request.getAttribute("subjects");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <a href="${pageContext.request.contextPath}/courses">Courses</a> &gt; 
    <span><%= semester != null ? semester.getName() : "Subjects" %></span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;">Subjects — <%= semester != null ? semester.getName() : "" %></h1>
    <p style="color: var(--text-muted);">Select a subject to access learning topics, practice questions, and subject tests.</p>
</div>

<div class="grid grid-3">
    <%
        if (subjects != null && !subjects.isEmpty()) {
            for (Subject sub : subjects) {
    %>
        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
                <span class="badge-tag badge-easy"><%= sub.getCode() %></span>
                <span style="font-size: 0.85rem; color: var(--text-muted);"><%= sub.getTopicCount() %> Topics</span>
            </div>
            <h3 class="card-title"><%= sub.getName() %></h3>
            <p class="card-desc"><%= sub.getDescription() %></p>
            <div style="display: flex; gap: 10px;">
                <a href="${pageContext.request.contextPath}/topics?subjectId=<%= sub.getId() %>" class="btn btn-primary btn-sm" style="flex: 1;">Topics</a>
                <a href="${pageContext.request.contextPath}/test?subjectId=<%= sub.getId() %>" class="btn btn-secondary btn-sm">Tests</a>
            </div>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="grid-column: 1 / -1; text-align: center;">
            <p>No subjects added for this semester yet.</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
