<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Topic> allTopics = (List<Topic>) request.getAttribute("topics");
    Topic selectedTopic = (Topic) request.getAttribute("selectedTopic");
    LearningContent content = (LearningContent) request.getAttribute("content");
    List<Question> questions = (List<Question>) request.getAttribute("questions");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Quick Study Mode</span>
</div>

<div style="background: linear-gradient(135deg, rgba(11, 16, 32, 0.85), rgba(139, 92, 246, 0.18)); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px); border: 1px solid rgba(139, 92, 246, 0.3); padding: 28px; border-radius: var(--radius-lg); margin-bottom: 30px; box-shadow: var(--shadow-glow);">
    <div style="display: flex; justify-content: space-between; align-items: center;">
        <div>
            <span class="badge-tag" style="background: rgba(34, 211, 238, 0.15); color: #22d3ee; border: 1px solid rgba(34, 211, 238, 0.3); font-weight: 700;">⚡ Rapid Exam Revision</span>
            <h1 style="font-size: 2rem; margin-top: 6px;">Quick Study Mode</h1>
            <p style="color: var(--text-muted); font-size: 0.95rem;">Structured 5-minute revision sequence designed for fast pre-exam review.</p>
        </div>

        <form action="${pageContext.request.contextPath}/quick-study" method="GET" style="display: flex; gap: 10px;">
            <select name="topicId" class="form-control" style="width: 260px;" onchange="this.form.submit()">
                <option value="">-- Choose Topic to Revise --</option>
                <%
                    if (allTopics != null) {
                        for (Topic t : allTopics) {
                %>
                    <option value="<%= t.getId() %>" <%= selectedTopic != null && selectedTopic.getId() == t.getId() ? "selected" : "" %>><%= t.getTitle() %></option>
                <%
                        }
                    }
                %>
            </select>
        </form>
    </div>
</div>

<% if (selectedTopic != null) { %>

    <!-- Step Navigator -->
    <div style="display: flex; gap: 12px; margin-bottom: 24px; overflow-x: auto; padding-bottom: 8px;">
        <button class="btn btn-primary btn-sm tab-btn active" data-tab="step1">1. Definitions</button>
        <button class="btn btn-secondary btn-sm tab-btn" data-tab="step2">2. Concept & Analogy</button>
        <button class="btn btn-secondary btn-sm tab-btn" data-tab="step3">3. Code Example</button>
        <button class="btn btn-secondary btn-sm tab-btn" data-tab="step4">4. Formulas</button>
        <button class="btn btn-secondary btn-sm tab-btn" data-tab="step5">5. Practice Quiz</button>
    </div>

    <!-- Step 1: Definitions -->
    <div id="step1" class="tab-content">
        <div class="card">
            <h3 class="card-title" style="color: var(--secondary);">📌 Key Definitions for <%= selectedTopic.getTitle() %></h3>
            <%
                if (content != null && content.getDefinitions() != null && !content.getDefinitions().isEmpty()) {
                    for (Definition d : content.getDefinitions()) {
            %>
                <div style="margin-bottom: 16px; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 12px;">
                    <div style="font-weight: 700; font-size: 1.1rem; color: var(--text-main);"><%= d.getTerm() %></div>
                    <div style="color: var(--text-muted); font-size: 0.95rem; margin-top: 4px;"><%= d.getDefinition() %></div>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color: var(--text-muted);">No key definitions registered for this topic.</p>
            <%
                }
            %>
        </div>
    </div>

    <!-- Step 2: Concept & Analogy -->
    <div id="step2" class="tab-content" style="display: none;">
        <div class="card">
            <h3 class="card-title" style="color: var(--primary);">📘 Academic Explanation</h3>
            <p style="color: #cbd5e1; white-space: pre-line; line-height: 1.7;"><%= content != null ? content.getConceptExplanation() : "" %></p>

            <div style="background: var(--primary-light); padding: 18px; border-radius: var(--radius-md); margin-top: 20px; border: 1px solid rgba(99,102,241,0.3);">
                <h4 style="color: #a5b4fc; margin-bottom: 6px;">💡 Simple Analogy</h4>
                <p style="font-size: 0.95rem; color: var(--text-main); line-height: 1.6;"><%= content != null ? content.getSimpleExplanation() : "" %></p>
            </div>
        </div>
    </div>

    <!-- Step 3: Code Example -->
    <div id="step3" class="tab-content" style="display: none;">
        <div class="card">
            <h3 class="card-title" style="color: var(--success);">💻 Code Implementation</h3>
            <%
                if (content != null && content.getExamples() != null && !content.getExamples().isEmpty()) {
                    for (Example ex : content.getExamples()) {
            %>
                <div style="margin-bottom: 20px;">
                    <h4 style="margin-bottom: 8px;"><%= ex.getTitle() %></h4>
                    <pre><code><%= ex.getCodeOrText() %></code></pre>
                    <p style="font-size: 0.9rem; color: var(--text-muted);"><%= ex.getExplanation() %></p>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color: var(--text-muted);">No code examples available for this topic.</p>
            <%
                }
            %>
        </div>
    </div>

    <!-- Step 4: Formulas -->
    <div id="step4" class="tab-content" style="display: none;">
        <div class="card">
            <h3 class="card-title" style="color: var(--warning);">📐 Formulas & Complexity Rules</h3>
            <%
                if (content != null && content.getFormulas() != null && !content.getFormulas().isEmpty()) {
                    for (Formula f : content.getFormulas()) {
            %>
                <div style="margin-bottom: 16px;">
                    <div style="font-weight: 700; color: var(--warning);"><%= f.getTitle() %></div>
                    <code style="display: block; background: #090d16; padding: 10px; border-radius: var(--radius-sm); margin: 6px 0; color: #38bdf8;"><%= f.getFormulaText() %></code>
                    <p style="font-size: 0.85rem; color: var(--text-muted);"><%= f.getExplanation() %></p>
                </div>
            <%
                    }
                } else {
            %>
                <p style="color: var(--text-muted);">No mathematical formulas required for this topic.</p>
            <%
                }
            %>
        </div>
    </div>

    <!-- Step 5: Practice Quiz -->
    <div id="step5" class="tab-content" style="display: none;">
        <div class="card" style="text-align: center; padding: 40px;">
            <h3 class="card-title">🎯 Ready for a Quick MCQ Quiz?</h3>
            <p class="card-desc">Test how well you remembered the definitions and code logic.</p>
            <a href="${pageContext.request.contextPath}/practice?topicId=<%= selectedTopic.getId() %>" class="btn btn-primary">
                Start Practice MCQs →
            </a>
        </div>
    </div>

<% } else { %>
    <div class="card" style="text-align: center; padding: 50px;">
        <h3 style="margin-bottom: 10px;">Select a topic above to begin Quick Revision</h3>
        <p style="color: var(--text-muted);">Choose topics like Linked Lists, Encapsulation, or 3NF Normalization to start your 5-minute study flow.</p>
    </div>
<% } %>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
