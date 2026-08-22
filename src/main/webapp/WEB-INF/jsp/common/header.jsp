<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.eduforge.model.User" %>
<%@ page import="com.eduforge.util.SessionUtil" %>
<%
    User currentUser = SessionUtil.getLoggedInUser(request);
    boolean isLoggedIn = (currentUser != null);
    boolean isAdmin = SessionUtil.isAdmin(request);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>EduForge — Learn • Practice • Master</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="${pageContext.request.contextPath}/js/main.js" defer></script>
</head>
<body>

<header class="navbar">
    <div class="container nav-container">
        <a href="${pageContext.request.contextPath}/" class="logo">
            <span class="logo-badge">EF</span> EduForge
        </a>

        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/home">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/courses">Courses</a></li>
            <% if (isLoggedIn && !isAdmin) { %>
                <li><a href="${pageContext.request.contextPath}/student/dashboard">Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/practice">Practice</a></li>
                <li><a href="${pageContext.request.contextPath}/test">Tests</a></li>
                <li><a href="${pageContext.request.contextPath}/quick-study">Quick Study</a></li>
                <li><a href="${pageContext.request.contextPath}/progress">My Progress</a></li>
            <% } else if (isAdmin) { %>
                <li><a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/courses">Manage Courses</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/subjects">Subjects</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/questions">Questions</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/tests">Tests</a></li>
            <% } %>
        </ul>

        <div class="nav-actions">
            <!-- Global Search Form -->
            <form action="${pageContext.request.contextPath}/search" method="GET" style="display: flex; gap: 6px;">
                <input type="text" name="q" placeholder="Search topics, SQL, Java..." class="form-control" style="padding: 6px 12px; font-size: 0.85rem; width: 180px;">
                <button type="submit" class="btn btn-secondary btn-sm">🔍</button>
            </form>

            <% if (isLoggedIn) { %>
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-secondary btn-sm">
                    👤 <%= currentUser.getName() %> (Lvl <%= currentUser.getLevel() %>)
                </a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger btn-sm">Logout</a>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Login</a>
                <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Register</a>
            <% } %>
        </div>
    </div>
</header>

<main class="main-content">
<div class="container">
