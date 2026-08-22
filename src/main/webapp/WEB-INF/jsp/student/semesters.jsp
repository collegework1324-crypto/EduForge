<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Course" %>
<%@ page import="com.eduforge.model.Semester" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Course course = (Course) request.getAttribute("course");
    List<Semester> semesters = (List<Semester>) request.getAttribute("semesters");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <a href="${pageContext.request.contextPath}/courses">Courses</a> &gt; 
    <span><%= course != null ? course.getName() : "Semesters" %></span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;"><%= course != null ? course.getName() : "Semesters" %></h1>
    <p style="color: var(--text-muted);">Choose your current semester or academic year to view subject modules.</p>
</div>

<div class="grid grid-3">
    <%
        if (semesters != null && !semesters.isEmpty()) {
            for (Semester s : semesters) {
    %>
        <div class="card" style="text-align: center;">
            <div style="width: 56px; height: 56px; border-radius: 50%; background: var(--secondary-hover); color: #fff; font-weight: 800; font-size: 1.4rem; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">
                <%= s.getSemesterNumber() %>
            </div>
            <h3 class="card-title"><%= s.getName() %></h3>
            <p class="card-desc"><%= s.getSubjectCount() %> Core Subjects Available</p>
            <a href="${pageContext.request.contextPath}/subjects?semesterId=<%= s.getId() %>" class="btn btn-primary" style="width: 100%;">
                Browse Subjects →
            </a>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="grid-column: 1 / -1; text-align: center;">
            <p>No semesters available for this course yet.</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
