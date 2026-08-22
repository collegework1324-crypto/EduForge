<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Subject" %>
<%@ page import="com.eduforge.model.Topic" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Subject subject = (Subject) request.getAttribute("subject");
    List<Topic> topics = (List<Topic>) request.getAttribute("topics");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <a href="${pageContext.request.contextPath}/courses">Courses</a> &gt; 
    <span><%= subject != null ? subject.getName() : "Topics" %></span>
</div>

<div style="margin-bottom: 30px; display: flex; justify-content: space-between; align-items: flex-end;">
    <div>
        <h1 style="font-size: 2.2rem;"><%= subject != null ? subject.getName() : "Topics" %></h1>
        <p style="color: var(--text-muted);">Choose a topic to start studying explanations, definitions, formulas, and practice questions.</p>
    </div>
    <% if (subject != null) { %>
        <a href="${pageContext.request.contextPath}/test?subjectId=<%= subject.getId() %>" class="btn btn-secondary">📝 Take Subject Test</a>
    <% } %>
</div>

<div class="grid grid-2">
    <%
        if (topics != null && !topics.isEmpty()) {
            for (Topic t : topics) {
    %>
        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
                <span class="badge-tag badge-easy">Topic <%= t.getTopicOrder() %></span>
                <a href="${pageContext.request.contextPath}/quick-study?topicId=<%= t.getId() %>" style="font-size: 0.85rem; color: var(--secondary);">⚡ Quick Revision</a>
            </div>
            <h3 class="card-title"><%= t.getTitle() %></h3>
            <p class="card-desc"><%= t.getDescription() %></p>
            <div style="display: flex; gap: 12px; margin-top: 16px;">
                <a href="${pageContext.request.contextPath}/learn?topicId=<%= t.getId() %>" class="btn btn-primary btn-sm" style="flex: 1;">
                    📖 Learn Concept
                </a>
                <a href="${pageContext.request.contextPath}/practice?topicId=<%= t.getId() %>" class="btn btn-secondary btn-sm" style="flex: 1;">
                    🎯 Practice MCQs
                </a>
            </div>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="grid-column: 1 / -1; text-align: center;">
            <p>No learning topics available for this subject yet.</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
