package com.eduforge.filter;

import com.eduforge.model.User;
import com.eduforge.util.SessionUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Static resources bypass filter
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/") || path.endsWith(".css") || path.endsWith(".js")) {
            chain.doFilter(request, response);
            return;
        }

        // Public URLs
        if (path.equals("/") || path.equals("/index.jsp") || path.equals("/home") || path.equals("/login") 
                || path.equals("/register") || path.equals("/logout") || path.equals("/health") || path.startsWith("/auth/")) {
            chain.doFilter(request, response);
            return;
        }

        User user = SessionUtil.getLoggedInUser(req);

        // Admin section protection
        if (path.startsWith("/admin")) {
            if (user == null) {
                res.sendRedirect(req.getContextPath() + "/login?error=Please login as Admin to access this section");
                return;
            }
            if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
                res.sendRedirect(req.getContextPath() + "/student/dashboard?error=Unauthorized Admin Access");
                return;
            }
        }

        // Student protected routes
        if (path.startsWith("/student") || path.equals("/dashboard") || path.equals("/profile") 
                || path.equals("/quick-study") || path.equals("/progress")) {
            if (user == null) {
                res.sendRedirect(req.getContextPath() + "/login?error=Please login to continue");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
