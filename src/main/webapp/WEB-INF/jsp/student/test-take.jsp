<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.Test" %>
<%@ page import="com.eduforge.model.Question" %>
<%@ page import="com.eduforge.model.MCQOption" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    Test test = (Test) request.getAttribute("test");
%>

<% if (test != null) { %>

    <form id="testForm" action="${pageContext.request.contextPath}/test/submit" method="POST">
        <input type="hidden" name="testId" value="<%= test.getId() %>">
        <input type="hidden" id="timeTakenSeconds" name="timeTakenSeconds" value="0">

        <!-- Sticky Header Bar for Test -->
        <div style="background: rgba(11, 16, 32, 0.85); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px); border: 1px solid rgba(139, 92, 246, 0.3); padding: 20px 28px; border-radius: var(--radius-lg); margin-bottom: 24px; display: flex; justify-content: space-between; align-items: center; position: sticky; top: 80px; z-index: 900; box-shadow: var(--shadow-glow);">
            <div>
                <span class="badge-tag" style="background: rgba(34, 211, 238, 0.15); color: #22d3ee; border: 1px solid rgba(34, 211, 238, 0.3); font-weight: 700;"><%= test.getSubjectName() %></span>
                <h2 style="font-size: 1.5rem; margin-top: 4px;"><%= test.getTitle() %></h2>
            </div>
            <div style="display: flex; align-items: center; gap: 20px;">
                <div style="background: rgba(245, 158, 11, 0.12); border: 1px solid rgba(245, 158, 11, 0.3); padding: 6px 16px; border-radius: var(--radius-md); text-align: center;">
                    <div style="font-size: 0.75rem; color: #fef08a; text-transform: uppercase; font-weight: 700; letter-spacing: 0.5px;">Time Remaining</div>
                    <div id="testTimer" data-minutes="<%= test.getTimeLimitMinutes() %>" style="font-size: 1.6rem; font-weight: 800; color: #f59e0b; font-family: var(--font-heading);">
                        <%= test.getTimeLimitMinutes() %>:00
                    </div>
                </div>
                <button type="submit" class="btn btn-success">Submit Test Now ✓</button>
            </div>
        </div>

        <!-- Questions Loop -->
        <div style="display: flex; flex-direction: column; gap: 24px;">
            <%
                List<Question> questions = test.getQuestions();
                if (questions != null && !questions.isEmpty()) {
                    int idx = 1;
                    for (Question q : questions) {
            %>
                <div class="card">
                    <div style="font-weight: 700; color: var(--primary); font-size: 0.9rem; margin-bottom: 8px;">
                        QUESTION <%= idx++ %> OF <%= questions.size() %>
                    </div>
                    <h3 style="font-size: 1.15rem; margin-bottom: 16px;"><%= q.getQuestionText() %></h3>

                    <% if (q.getCodeSnippet() != null && !q.getCodeSnippet().isEmpty()) { %>
                        <pre><code><%= q.getCodeSnippet() %></code></pre>
                    <% } %>

                    <% if (q.getOptions() != null) { %>
                        <div class="options-grid" style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; margin-top: 16px;">
                            <% for (MCQOption opt : q.getOptions()) { %>
                                <label class="option-card" style="background: var(--bg-main); border: 1px solid var(--border-color); padding: 14px 18px; border-radius: var(--radius-md); cursor: pointer; display: flex; align-items: center; gap: 12px;">
                                    <input type="radio" name="q_<%= q.getId() %>" value="<%= opt.getId() %>" style="accent-color: var(--primary);">
                                    <span style="font-weight: 700; color: var(--primary);"><%= opt.getOptionLabel() %>)</span>
                                    <span style="font-size: 0.95rem; color: var(--text-main);"><%= opt.getOptionText() %></span>
                                </label>
                            <% } %>
                        </div>
                    <% } %>
                </div>
            <%
                    }
                }
            %>
        </div>

        <div style="text-align: center; margin-top: 30px;">
            <button type="submit" class="btn btn-success" style="padding: 14px 36px; font-size: 1.1rem;">
                Submit Complete Test ✓
            </button>
        </div>
    </form>

<% } else { %>
    <div class="card" style="text-align: center;">
        <p>Test not found.</p>
        <a href="${pageContext.request.contextPath}/test" class="btn btn-primary" style="margin-top: 16px;">Back to Tests</a>
    </div>
<% } %>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
