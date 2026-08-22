<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Course" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<section class="hero">
    <span class="hero-tag">✨ Traditional Java Web Platform for Computer Science & IT</span>
    <h1 class="hero-title">Learn • Practice • Master</h1>
    <p class="hero-subtitle">
        EduForge empowers engineering and computer science students to master complex concepts, practice subject-wise MCQs & coding, test their knowledge, and pinpoint weak topics for targeted improvement.
    </p>
    <div class="hero-buttons">
        <a href="${pageContext.request.contextPath}/register" class="btn btn-primary" style="padding: 14px 28px; font-size: 1.1rem;">
            🚀 Start Learning Now
        </a>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary" style="padding: 14px 28px; font-size: 1.1rem;">
            📚 Explore Subjects
        </a>
    </div>
</section>

<!-- Feature Cards -->
<section style="margin: 60px 0;">
    <div style="text-align: center; margin-bottom: 40px;">
        <span class="badge-tag badge-easy">Core Features</span>
        <h2 style="font-size: 2.2rem; margin-top: 10px;">Everything You Need to Excel in Exams</h2>
    </div>

    <div class="grid grid-3">
        <div class="card">
            <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary); margin-bottom: 16px;">📖</div>
            <h3 class="card-title">Learn Concepts</h3>
            <p class="card-desc">Academic explanations paired with beginner-friendly "Explain Simply" sections, real-world examples, and mathematical formulas.</p>
        </div>

        <div class="card">
            <div class="stat-icon" style="background: rgba(6,182,212,0.2); color: var(--secondary); margin-bottom: 16px;">🎯</div>
            <h3 class="card-title">Practice Questions</h3>
            <p class="card-desc">Topic-wise MCQs, code output prediction exercises, faulty code debugging, and structured Java programming challenges.</p>
        </div>

        <div class="card">
            <div class="stat-icon" style="background: rgba(16,185,129,0.2); color: var(--success); margin-bottom: 16px;">⚡</div>
            <h3 class="card-title">Take Timed Tests</h3>
            <p class="card-desc">Simulate semester exams with topic and subject tests, instant score breakdown, and detailed answer explanations.</p>
        </div>

        <div class="card">
            <div class="stat-icon" style="background: rgba(245,158,11,0.2); color: var(--warning); margin-bottom: 16px;">🔍</div>
            <h3 class="card-title">Identify Weak Topics</h3>
            <p class="card-desc">Automatic accuracy tracking highlights your weak subjects and generates customized practice recommendations.</p>
        </div>

        <div class="card">
            <div class="stat-icon" style="background: rgba(239,68,68,0.2); color: var(--danger); margin-bottom: 16px;">🔥</div>
            <h3 class="card-title">Earn XP & Badges</h3>
            <p class="card-desc">Stay motivated with a gamified learning streak, XP progression levels, and unlockable student achievement badges.</p>
        </div>

        <div class="card">
            <div class="stat-icon" style="background: rgba(99,102,241,0.2); color: var(--primary); margin-bottom: 16px;">🚀</div>
            <h3 class="card-title">Quick Revision Mode</h3>
            <p class="card-desc">Rapid exam preparation mode presenting definitions, formulas, key points, practice questions, and mini-tests in sequence.</p>
        </div>
    </div>
</section>

<!-- How EduForge Works -->
<section style="background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg); padding: 50px 40px; margin: 60px 0;">
    <div style="text-align: center; margin-bottom: 40px;">
        <span class="badge-tag badge-easy">Learning Philosophy</span>
        <h2 style="font-size: 2.2rem; margin-top: 10px;">How EduForge Works</h2>
    </div>

    <div class="grid grid-4" style="text-align: center;">
        <div>
            <div style="width: 48px; height: 48px; border-radius: 50%; background: var(--primary); color: #fff; font-weight: 800; font-size: 1.4rem; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">1</div>
            <h4>Choose Subject</h4>
            <p style="color: var(--text-muted); font-size: 0.9rem; margin-top: 8px;">Select your course, semester, and target subject like Java, Data Structures, or DBMS.</p>
        </div>

        <div>
            <div style="width: 48px; height: 48px; border-radius: 50%; background: var(--secondary); color: #fff; font-weight: 800; font-size: 1.4rem; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">2</div>
            <h4>Learn Concept</h4>
            <p style="color: var(--text-muted); font-size: 0.9rem; margin-top: 8px;">Read technical definitions, simple explanations, code examples, and mathematical formulas.</p>
        </div>

        <div>
            <div style="width: 48px; height: 48px; border-radius: 50%; background: var(--warning); color: #fff; font-weight: 800; font-size: 1.4rem; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">3</div>
            <h4>Practice & Test</h4>
            <p style="color: var(--text-muted); font-size: 0.9rem; margin-top: 8px;">Solve MCQs, output prediction exercises, and take timed subject evaluation tests.</p>
        </div>

        <div>
            <div style="width: 48px; height: 48px; border-radius: 50%; background: var(--success); color: #fff; font-weight: 800; font-size: 1.4rem; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">4</div>
            <h4>Track & Improve</h4>
            <p style="color: var(--text-muted); font-size: 0.9rem; margin-top: 8px;">View accuracy stats, resolve weak topic recommendations, and level up your skills.</p>
        </div>
    </div>
</section>

<!-- Courses Offered -->
<section style="margin: 60px 0;">
    <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 30px;">
        <div>
            <span class="badge-tag badge-easy">Academic Programs</span>
            <h2 style="font-size: 2rem; margin-top: 8px;">Supported Courses & Degrees</h2>
        </div>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary btn-sm">View All Courses →</a>
    </div>

    <div class="grid grid-3">
        <%
            List<Course> courses = (List<Course>) request.getAttribute("courses");
            if (courses != null && !courses.isEmpty()) {
                for (Course c : courses) {
        %>
            <div class="card">
                <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 12px;">
                    <span style="padding: 6px 12px; background: var(--primary-light); color: var(--primary); border-radius: var(--radius-sm); font-weight: 700; font-size: 0.9rem;"><%= c.getCode() %></span>
                    <h3 style="font-size: 1.15rem; margin: 0;"><%= c.getName() %></h3>
                </div>
                <p class="card-desc"><%= c.getDescription() %></p>
                <div style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--border-color); padding-top: 16px;">
                    <span style="font-size: 0.85rem; color: var(--text-muted);"><%= c.getSemesterCount() %> Semesters</span>
                    <a href="${pageContext.request.contextPath}/semesters?courseId=<%= c.getId() %>" class="btn btn-primary btn-sm">Explore Semesters</a>
                </div>
            </div>
        <%
                }
            } else {
        %>
            <div class="card" style="grid-column: 1 / -1; text-align: center;">
                <p>No courses available at the moment.</p>
            </div>
        <%
            }
        %>
    </div>
</section>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
