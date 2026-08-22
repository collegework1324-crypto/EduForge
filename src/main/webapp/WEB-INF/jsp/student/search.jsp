<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.eduforge.service.SearchService.SearchResultItem" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />

<%
    String query = (String) request.getAttribute("query");
    List<SearchResultItem> results = (List<SearchResultItem>) request.getAttribute("results");
%>

<div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/home">Home</a> &gt; 
    <span>Search Results</span>
</div>

<div style="margin-bottom: 30px;">
    <h1 style="font-size: 2.2rem;">Search Results for "<%= query != null ? query : "" %>"</h1>
    <p style="color: var(--text-muted);">Matches across courses, subjects, learning topics, and definitions.</p>
</div>

<div style="display: flex; flex-direction: column; gap: 16px;">
    <%
        if (results != null && !results.isEmpty()) {
            for (SearchResultItem item : results) {
    %>
        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                <span class="badge-tag badge-easy"><%= item.getCategory() %></span>
            </div>
            <h3 style="font-size: 1.2rem; margin-bottom: 6px;">
                <a href="${pageContext.request.contextPath}/<%= item.getLinkUrl() %>"><%= item.getTitle() %></a>
            </h3>
            <p style="color: var(--text-muted); font-size: 0.9rem;"><%= item.getSnippet() %></p>
        </div>
    <%
            }
        } else {
    %>
        <div class="card" style="text-align: center; padding: 40px;">
            <p>No results found for "<%= query != null ? query : "" %>". Try searching for "Java", "SQL", "Linked List", or "Normalization".</p>
        </div>
    <%
        }
    %>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
