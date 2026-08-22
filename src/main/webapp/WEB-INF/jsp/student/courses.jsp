<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Course" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Courses</span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;">Academic Programs & Courses</h1>
    <p style="color: var(--text-muted);">Select your undergraduate or postgraduate degree program to access structured semester syllabi.</p>
</div>

<div class="grid grid-3">
    <%
        List<Course> courses = (List<Course>) request.getAttribute("courses");
        if (courses != null && !courses.isEmpty()) {
            for (Course c : courses) {
    %>
        <div class="card">
            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px;">
                <span style="background: var(--primary-light); color: var(--primary); font-weight: 700; padding: 4px 10px; border-radius: var(--radius-sm);"><%= c.getCode() %></span>
                <span style="font-size: 0.85rem; color: var(--text-muted);"><%= c.getSemesterCount() %> Semesters</span>
            </div>
            <h3 class="card-title"><%= c.getName() %></h3>
            <p class="card-desc"><%= c.getDescription() %></p>
            <a href="${pageContext.request.contextPath}/semesters?courseId=<%= c.getId() %>" class="btn btn-primary" style="width: 100%;">
                Select Semesters →
            </a>
        </div>
    <%
            }
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
