<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<div style="max-width: 440px; margin: 40px auto; background: var(--bg-card); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px); border: 1px solid var(--border-color-glow); padding: 36px; border-radius: var(--radius-lg); box-shadow: var(--shadow-glow);">
    <div style="text-align: center; margin-bottom: 28px;">
        <span class="logo-badge" style="font-size: 1.2rem; padding: 6px 14px;">EF</span>
        <h2 style="font-size: 1.8rem; margin-top: 12px;">Welcome to EduForge</h2>
        <p style="color: var(--text-muted); font-size: 0.9rem;">Sign in to access your student dashboard & practice modules</p>
    </div>

    <% if (request.getAttribute("errorMessage") != null) { %>
        <div style="background: var(--danger-light); color: var(--danger); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px; border: 1px solid rgba(239,68,68,0.3);">
            ⚠️ <%= request.getAttribute("errorMessage") %>
        </div>
    <% } %>

    <% if (request.getParameter("logout") != null) { %>
        <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px; border: 1px solid rgba(16,185,129,0.3);">
            ✓ You have been logged out successfully.
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/login" method="POST">
        <div class="form-group">
            <label class="form-label" for="email">Email Address</label>
            <input type="email" id="email" name="email" class="form-control" placeholder="student@eduforge.com" required value="student@eduforge.com">
        </div>

        <div class="form-group">
            <label class="form-label" for="password">Password</label>
            <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required value="student123">
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; margin-top: 10px;">
            Sign In →
        </button>
    </form>

    <div style="background: var(--primary-light); border: 1px solid rgba(99,102,241,0.3); border-radius: var(--radius-md); padding: 14px; margin-top: 24px; font-size: 0.85rem; color: var(--text-muted);">
        <strong style="color: var(--text-main);">Demo Credentials:</strong><br>
        • Student: <code>student@eduforge.com</code> / <code>student123</code><br>
        • Admin: <code>admin@eduforge.com</code> / <code>admin123</code>
    </div>

    <div style="text-align: center; margin-top: 20px; font-size: 0.9rem; color: var(--text-muted);">
        Don't have an account? <a href="${pageContext.request.contextPath}/register">Register here</a>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
