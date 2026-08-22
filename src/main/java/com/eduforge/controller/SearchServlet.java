package com.eduforge.controller;

import com.eduforge.service.SearchService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    private SearchService searchService = new SearchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = req.getParameter("q");
        List<SearchService.SearchResultItem> results = searchService.search(query);

        req.setAttribute("query", query);
        req.setAttribute("results", results);

        req.getRequestDispatcher("/WEB-INF/jsp/student/search.jsp").forward(req, resp);
    }
}
