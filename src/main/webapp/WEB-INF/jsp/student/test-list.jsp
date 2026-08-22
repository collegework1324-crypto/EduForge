<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Test" %>
<%@ page import="com.eduforge.model.Subject" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Subject & Topic Tests</span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;">Evaluated Subject Tests</h1>
    <p style="color: var(--text-muted);">Simulate real college exam conditions with timed topic and subject assessment tests.</p>
</div>

<div class="grid grid-3">
    <%
        List<Test> tests = (List<Test>) request.getAttribute("tests");
        if (tests != null && !tests.isEmpty()) {
            for (Test t : tests) {
    %>
        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
                <span class="badge-tag badge-easy"><%= t.getTestType() %></span>
                <span style="font-size: 0.85rem; color: var(--warning); font-weight: 600;">⏱️ <%= t.getTimeLimitMinutes() %> Mins</span>
            </div>
            <h3 class="card-title"><%= t.getTitle() %></h3>
            <p class="card-desc"><%= t.getDescription() %></p>
            <div style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--border-color); padding-top: 16px; margin-top: 16px;">
                <span style="font-size: 0.85rem; color: var(--text-muted);"><%= t.getTotalQuestions() %> Questions • Pass: <%= t.getPassingScore() %>%</span>
                <a href="${pageContext.request.contextPath}/test/take?id=<%= t.getId() %>" class="btn btn-primary btn-sm">Start Test →</a>
            </div>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="grid-column: 1 / -1; text-align: center;">
            <p>No tests created yet. Admin can create tests from the admin panel.</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
