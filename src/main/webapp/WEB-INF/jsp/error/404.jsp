<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<div class="card" style="text-align: center; padding: 60px 20px; max-width: 540px; margin: 40px auto;">
    <div style="font-size: 4rem; margin-bottom: 10px;">🔍 404</div>
    <h2 style="font-size: 1.8rem; margin-bottom: 12px;">Page or Topic Not Found</h2>
    <p style="color: var(--text-muted); font-size: 0.95rem; margin-bottom: 24px;">The requested learning resource or page does not exist or has been moved.</p>
    <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Return to Homepage →</a>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
