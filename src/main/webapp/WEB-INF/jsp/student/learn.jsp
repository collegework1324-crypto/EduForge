<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Topic topic = (Topic) request.getAttribute("topic");
    LearningContent content = (LearningContent) request.getAttribute("content");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <a href="${pageContext.request.contextPath}/courses">Courses</a> &gt; 
    <span><%= topic != null ? topic.getTitle() : "Learn" %></span>
</div>

<% if (topic != null) { %>

    <div style="background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg); padding: 32px; margin-bottom: 30px;">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px;">
            <div>
                <span class="badge-tag badge-easy"><%= topic.getSubjectName() %></span>
                <h1 style="font-size: 2.2rem; margin-top: 8px;"><%= topic.getTitle() %></h1>
                <p style="color: var(--text-muted); font-size: 1rem;"><%= topic.getDescription() %></p>
            </div>
            <div style="display: flex; gap: 10px;">
                <a href="${pageContext.request.contextPath}/quick-study?topicId=<%= topic.getId() %>" class="btn btn-secondary btn-sm">⚡ Quick Study</a>
                <a href="${pageContext.request.contextPath}/practice?topicId=<%= topic.getId() %>" class="btn btn-primary btn-sm">🎯 Practice MCQs</a>
            </div>
        </div>

        <!-- Academic Concept Explanation -->
        <div style="margin-top: 24px; border-top: 1px solid var(--border-color); padding-top: 24px;">
            <h3 style="font-size: 1.3rem; color: var(--primary); margin-bottom: 12px;">📘 Academic Concept Explanation</h3>
            <div style="color: #cbd5e1; font-size: 1rem; white-space: pre-line; line-height: 1.7;">
                <%= content != null && content.getConceptExplanation() != null ? content.getConceptExplanation() : "Academic explanation currently being updated by instructor." %>
            </div>
        </div>

        <!-- Explain Simply Section -->
        <div style="background: var(--primary-light); border: 1px solid rgba(99,102,241,0.3); border-radius: var(--radius-md); padding: 24px; margin-top: 28px;">
            <h3 style="font-size: 1.2rem; color: #a5b4fc; margin-bottom: 8px; display: flex; align-items: center; gap: 8px;">
                💡 Explain Simply (Beginner Analogy)
            </h3>
            <div style="color: var(--text-main); font-size: 0.95rem; line-height: 1.6; white-space: pre-line;">
                <%= content != null && content.getSimpleExplanation() != null ? content.getSimpleExplanation() : "An easy, intuitive explanation suitable for beginners." %>
            </div>
        </div>
    </div>

    <!-- Definitions & Formulas Grid -->
    <div class="grid grid-2" style="gap: 24px; margin-bottom: 30px;">
        <!-- Important Definitions -->
        <div class="card">
            <h3 class="card-title" style="color: var(--secondary);">📌 Key Definitions</h3>
            <%
                if (content != null && content.getDefinitions() != null && !content.getDefinitions().isEmpty()) {
                    for (Definition d : content.getDefinitions()) {
            %>
                <div style="margin-bottom: 16px; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 12px;">
                    <div style="font-weight: 700; color: var(--text-main); font-size: 1.05rem;"><%= d.getTerm() %></div>
                    <div style="color: var(--text-muted); font-size: 0.9rem; margin-top: 4px;"><%= d.getDefinition() %></div>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color: var(--text-muted);">No specific definitions listed.</p>
            <%
                }
            %>
        </div>

        <!-- Formulas & Complexity Rules -->
        <div class="card">
            <h3 class="card-title" style="color: var(--warning);">📐 Formulas & Mathematical Rules</h3>
            <%
                if (content != null && content.getFormulas() != null && !content.getFormulas().isEmpty()) {
                    for (Formula f : content.getFormulas()) {
            %>
                <div style="margin-bottom: 16px; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 12px;">
                    <div style="font-weight: 700; color: var(--warning);"><%= f.getTitle() %></div>
                    <code style="display: block; background: #090d16; padding: 8px 12px; border-radius: var(--radius-sm); margin: 6px 0; color: #38bdf8;"><%= f.getFormulaText() %></code>
                    <div style="color: var(--text-muted); font-size: 0.85rem;"><%= f.getExplanation() %></div>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color: var(--text-muted);">No formulas required for this conceptual topic.</p>
            <%
                }
            %>
        </div>
    </div>

    <!-- Code & Real World Examples -->
    <%
        if (content != null && content.getExamples() != null && !content.getExamples().isEmpty()) {
            for (Example ex : content.getExamples()) {
    %>
        <div class="card" style="margin-bottom: 24px;">
            <h3 class="card-title" style="color: var(--success);">💻 Code Example: <%= ex.getTitle() %></h3>
            <pre><code><%= ex.getCodeOrText() %></code></pre>
            <p style="color: var(--text-muted); font-size: 0.9rem; margin-top: 8px;"><strong>Explanation:</strong> <%= ex.getExplanation() %></p>
        </div>
    <%
            }
        }
    %>

    <!-- Important Points Revision Summary -->
    <div class="card" style="margin-bottom: 30px;">
        <h3 class="card-title">📝 Summary & Revision Points</h3>
        <ul style="margin-left: 20px; color: var(--text-muted); line-height: 1.8;">
            <%
                if (content != null && content.getImportantPoints() != null && !content.getImportantPoints().isEmpty()) {
                    for (ImportantPoint p : content.getImportantPoints()) {
            %>
                <li><%= p.getPointText() %></li>
            <%
                    }
                } else if (content != null && content.getSummary() != null) {
            %>
                <li style="white-space: pre-line;"><%= content.getSummary() %></li>
            <%
                } else {
            %>
                <li>Review the concept definitions and example code before taking the test.</li>
            <%
                }
            %>
        </ul>
    </div>

    <!-- Action Bar -->
    <div style="display: flex; justify-content: space-between; align-items: center; background: var(--bg-card); border: 1px solid var(--border-color); padding: 20px 28px; border-radius: var(--radius-lg);">
        <div>
            <h4 style="font-size: 1.1rem;">Finished Reading?</h4>
            <p style="color: var(--text-muted); font-size: 0.9rem;">Test your understanding with practice MCQs now!</p>
        </div>
        <a href="${pageContext.request.contextPath}/practice?topicId=<%= topic.getId() %>" class="btn btn-primary">
            🎯 Practice MCQs on <%= topic.getTitle() %> →
        </a>
    </div>

<% } else { %>
    <div class="card" style="text-align: center;">
        <p>Learning content not found.</p>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary" style="margin-top: 16px;">Back to Courses</a>
    </div>
<% } %>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
