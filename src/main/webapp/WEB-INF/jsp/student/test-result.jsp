<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.model.TestAttempt" %>
<%@ page import="com.eduforge.model.TestAnswer" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    TestAttempt attempt = (TestAttempt) request.getAttribute("attempt");
    boolean passed = (attempt != null && attempt.getPercentage() >= 60.0);
%>

<% if (attempt != null) { %>

    <!-- Result Banner -->
    <div style="background: <%= passed ? "linear-gradient(135deg, #064e3b, #047857)" : "linear-gradient(135deg, #881337, #be123c)" %>; border: 1px solid <%= passed ? "rgba(16,185,129,0.4)" : "rgba(239,68,68,0.4)" %>; border-radius: var(--radius-lg); padding: 36px; text-align: center; margin-bottom: 30px; box-shadow: var(--shadow-md);">
        <div style="font-size: 3rem; margin-bottom: 10px;"><%= passed ? "🎉" : "💪" %></div>
        <h1 style="font-size: 2.2rem; color: #fff;"><%= passed ? "Test Passed Successfully!" : "Test Completed — Keep Practicing!" %></h1>
        <p style="color: #cbd5e1; font-size: 1.1rem; margin-top: 6px;"><%= attempt.getTestTitle() %> (<%= attempt.getSubjectName() %>)</p>

        <div style="display: flex; justify-content: center; gap: 40px; margin-top: 24px;">
            <div>
                <div style="font-size: 2.2rem; font-weight: 800; color: #fff;"><%= String.format("%.1f", attempt.getPercentage()) %>%</div>
                <div style="font-size: 0.85rem; color: #cbd5e1; text-transform: uppercase;">Score Percentage</div>
            </div>
            <div>
                <div style="font-size: 2.2rem; font-weight: 800; color: #fff;"><%= attempt.getCorrectCount() %> / <%= attempt.getTotalQuestions() %></div>
                <div style="font-size: 0.85rem; color: #cbd5e1; text-transform: uppercase;">Correct Answers</div>
            </div>
            <div>
                <div style="font-size: 2.2rem; font-weight: 800; color: #fff;"><%= attempt.getScore() %></div>
                <div style="font-size: 0.85rem; color: #cbd5e1; text-transform: uppercase;">Total Score Points</div>
            </div>
            <div>
                <div style="font-size: 2.2rem; font-weight: 800; color: #fff;"><%= attempt.getTimeTakenSeconds() %>s</div>
                <div style="font-size: 0.85rem; color: #cbd5e1; text-transform: uppercase;">Time Taken</div>
            </div>
        </div>
    </div>

    <!-- Question Review Section -->
    <div style="margin-bottom: 30px;">
        <h2 style="font-size: 1.8rem; margin-bottom: 20px;">Question Breakdown & Answer Review</h2>

        <div style="display: flex; flex-direction: column; gap: 20px;">
            <%
                List<TestAnswer> answers = attempt.getAnswers();
                if (answers != null && !answers.isEmpty()) {
                    int num = 1;
                    for (TestAnswer ans : answers) {
            %>
                <div class="card" style="border-left: 4px solid <%= ans.isCorrect() ? "var(--success)" : "var(--danger)" %>;">
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
                        <span class="badge-tag <%= ans.isCorrect() ? "badge-easy" : "badge-hard" %>">
                            Q<%= num++ %> • <%= ans.isCorrect() ? "Correct ✓" : "Incorrect ❌" %>
                        </span>
                        <span style="font-size: 0.85rem; color: var(--text-muted);">Points: <%= ans.getScoreEarned() %></span>
                    </div>

                    <h4 style="font-size: 1.1rem; margin-bottom: 10px;"><%= ans.getQuestionText() %></h4>

                    <div style="background: var(--bg-main); padding: 12px 16px; border-radius: var(--radius-md); font-size: 0.9rem; margin: 10px 0;">
                        <div style="color: var(--text-main);"><strong>Your Submitted Option:</strong> <%= ans.getUserAnswer() != null && !ans.getUserAnswer().isEmpty() ? ans.getUserAnswer() : "Not Attempted" %></div>
                    </div>

                    <div style="color: var(--text-muted); font-size: 0.9rem; margin-top: 10px;">
                        <strong>Explanation:</strong> <%= ans.getExplanation() %>
                    </div>
                </div>
            <%
                    }
                }
            %>
        </div>
    </div>

    <div style="display: flex; justify-content: center; gap: 16px; margin-top: 30px;">
        <a href="${pageContext.request.contextPath}/test" class="btn btn-secondary">Back to Test List</a>
        <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-primary">Go to Dashboard →</a>
    </div>

<% } else { %>
    <div class="card" style="text-align: center;">
        <p>Test attempt result not found.</p>
        <a href="${pageContext.request.contextPath}/test" class="btn btn-primary" style="margin-top: 16px;">Back to Tests</a>
    </div>
<% } %>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
