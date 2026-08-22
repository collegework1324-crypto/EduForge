<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.*" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    List<Topic> topics = (List<Topic>) request.getAttribute("topics");
    Topic selectedTopic = (Topic) request.getAttribute("selectedTopic");
    LearningContent content = (LearningContent) request.getAttribute("content");
    String msg = request.getParameter("msg");
%>

<div style="margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center;">
    <div>
        <h1 style="font-size: 2rem;">Learning Content Manager</h1>
        <p style="color: var(--text-muted);">Manage concept explanations, beginner analogies, definitions, examples, and formulas.</p>
    </div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-sm">← Back to Admin Dashboard</a>
</div>

<!-- Select Topic Bar -->
<div class="card" style="margin-bottom: 30px;">
    <form action="${pageContext.request.contextPath}/admin/content" method="GET" style="display: flex; gap: 16px; align-items: center;">
        <label class="form-label" style="margin: 0; white-space: nowrap;">Select Topic to Edit:</label>
        <select name="topicId" class="form-control" onchange="this.form.submit()">
            <option value="">-- Choose Topic --</option>
            <%
                if (topics != null) {
                    for (Topic t : topics) {
            %>
                <option value="<%= t.getId() %>" <%= selectedTopic != null && selectedTopic.getId() == t.getId() ? "selected" : "" %>><%= t.getTitle() %> (<%= t.getSubjectName() %>)</option>
            <%
                    }
                }
            %>
        </select>
    </form>
</div>

<% if (selectedTopic != null) { %>

    <% if (msg != null) { %>
        <div style="background: var(--success-light); color: var(--success); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin-bottom: 20px;">
            ✓ <%= msg %>
        </div>
    <% } %>

    <!-- Main Content Form -->
    <div class="card" style="margin-bottom: 30px;">
        <h3 class="card-title">📝 Core Concept & Simple Explanation</h3>
        <form action="${pageContext.request.contextPath}/admin/content" method="POST">
            <input type="hidden" name="formType" value="mainContent">
            <input type="hidden" name="topicId" value="<%= selectedTopic.getId() %>">

            <div class="form-group">
                <label class="form-label">Academic Concept Explanation</label>
                <textarea name="conceptExplanation" class="form-control" rows="5" required><%= content != null && content.getConceptExplanation() != null ? content.getConceptExplanation() : "" %></textarea>
            </div>

            <div class="form-group">
                <label class="form-label">Explain Simply (Beginner Analogy)</label>
                <textarea name="simpleExplanation" class="form-control" rows="4" required><%= content != null && content.getSimpleExplanation() != null ? content.getSimpleExplanation() : "" %></textarea>
            </div>

            <div class="form-group">
                <label class="form-label">Revision Summary Points</label>
                <textarea name="summary" class="form-control" rows="3"><%= content != null && content.getSummary() != null ? content.getSummary() : "" %></textarea>
            </div>

            <button type="submit" class="btn btn-primary">Save Core Explanations ✓</button>
        </form>
    </div>

    <!-- Definitions & Examples Grid -->
    <div class="grid grid-2" style="gap: 30px; margin-bottom: 30px;">
        <!-- Definitions -->
        <div class="card">
            <h3 class="card-title">📌 Add Definition</h3>
            <form action="${pageContext.request.contextPath}/admin/content" method="POST" style="margin-bottom: 20px;">
                <input type="hidden" name="formType" value="addDefinition">
                <input type="hidden" name="topicId" value="<%= selectedTopic.getId() %>">

                <div class="form-group">
                    <label class="form-label">Term</label>
                    <input type="text" name="term" class="form-control" placeholder="e.g. Encapsulation" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Definition Text</label>
                    <textarea name="definition" class="form-control" rows="2" required></textarea>
                </div>

                <button type="submit" class="btn btn-secondary btn-sm">Add Definition</button>
            </form>

            <h4 style="font-size: 1rem; margin-top: 16px;">Existing Definitions:</h4>
            <%
                if (content != null && content.getDefinitions() != null) {
                    for (Definition d : content.getDefinitions()) {
            %>
                <div style="background: var(--bg-main); padding: 10px 14px; border-radius: var(--radius-sm); margin-top: 8px; font-size: 0.85rem; display: flex; justify-content: space-between; align-items: center;">
                    <div><strong><%= d.getTerm() %>:</strong> <%= d.getDefinition() %></div>
                    <a href="${pageContext.request.contextPath}/admin/content?action=deleteDef&id=<%= d.getId() %>&topicId=<%= selectedTopic.getId() %>" style="color: var(--danger); margin-left: 10px;">✕</a>
                </div>
            <%
                    }
                }
            %>
        </div>

        <!-- Formulas -->
        <div class="card">
            <h3 class="card-title">📐 Add Formula</h3>
            <form action="${pageContext.request.contextPath}/admin/content" method="POST" style="margin-bottom: 20px;">
                <input type="hidden" name="formType" value="addFormula">
                <input type="hidden" name="topicId" value="<%= selectedTopic.getId() %>">

                <div class="form-group">
                    <label class="form-label">Formula Title</label>
                    <input type="text" name="title" class="form-control" placeholder="e.g. Time Complexity" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Formula Expression</label>
                    <input type="text" name="formulaText" class="form-control" placeholder="e.g. O(N log N)" required>
                </div>

                <div class="form-group">
                    <label class="form-label">Explanation</label>
                    <input type="text" name="explanation" class="form-control">
                </div>

                <button type="submit" class="btn btn-secondary btn-sm">Add Formula</button>
            </form>
        </div>
    </div>

<% } else { %>
    <div class="card" style="text-align: center; padding: 40px;">
        <p>Please select a topic from the dropdown above to view and manage its learning content.</p>
    </div>
<% } %>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
