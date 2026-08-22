<%@ page contentType="text/html;charset=UTF-8" language="java" %>
</div><!-- /.container -->
</main><!-- /.main-content -->

<footer class="footer">
    <div class="container">
        <div class="footer-grid">
            <div class="footer-col">
                <div class="logo" style="margin-bottom: 12px;">
                    <span class="logo-badge">EF</span> EduForge
                </div>
                <p style="color: var(--text-muted); font-size: 0.9rem; margin-bottom: 16px;">
                    EduForge is an educational practice and learning platform built specifically for computer science and engineering students. Learn concepts, test your knowledge, solve coding problems, and track your performance.
                </p>
                <span class="hero-tag" style="margin: 0;">Learn • Practice • Master</span>
            </div>

            <div class="footer-col">
                <h4>Quick Links</h4>
                <ul>
                    <li><a href="${pageContext.request.contextPath}/home">Home</a></li>
                    <li><a href="${pageContext.request.contextPath}/courses">Explore Courses</a></li>
                    <li><a href="${pageContext.request.contextPath}/practice">Practice Questions</a></li>
                    <li><a href="${pageContext.request.contextPath}/test">Subject Tests</a></li>
                </ul>
            </div>

            <div class="footer-col">
                <h4>Student Portal</h4>
                <ul>
                    <li><a href="${pageContext.request.contextPath}/student/dashboard">Student Dashboard</a></li>
                    <li><a href="${pageContext.request.contextPath}/quick-study">Quick Revision Mode</a></li>
                    <li><a href="${pageContext.request.contextPath}/progress">Progress Tracker</a></li>
                    <li><a href="${pageContext.request.contextPath}/profile">My Badges & Profile</a></li>
                </ul>
            </div>

            <div class="footer-col">
                <h4>Administration</h4>
                <ul>
                    <li><a href="${pageContext.request.contextPath}/login">Student Login</a></li>
                    <li><a href="${pageContext.request.contextPath}/login">Admin Login</a></li>
                    <li><a href="${pageContext.request.contextPath}/register">New Student Registration</a></li>
                </ul>
            </div>
        </div>

        <div class="footer-bottom">
            <p>&copy; <%= java.time.Year.now().getValue() %> EduForge Educational Platform. All rights reserved. Designed for academic learning and excellence.</p>
        </div>
    </div>
</footer>

</body>
</html>
