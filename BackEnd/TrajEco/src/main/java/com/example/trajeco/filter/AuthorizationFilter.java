package com.example.trajeco.filter;

import com.example.trajeco.util.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Authorization filter.
 * Verifies that the authenticated user has the right to access certain resources.
 * Returns a 403 Forbidden response otherwise.
 */
@Component
@Order(2)
@WebFilter
public class AuthorizationFilter extends HttpFilter {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // List of resources requiring authorization
    private static final String[][] RESOURCES_WITH_AUTHORIZATION = {
            {"PUT", "users", "*"},
            {"GET", "users", "*"},
            {"DELETE", "users", "*"},
            {"POST", "trajet", "*"},
            {"PUT", "trajet", "*"},
            {"DELETE", "trajet", "*"},
            {"POST", "emissions", "*"},
            {"PUT", "emissions", "*"},
            {"DELETE", "emissions", "*"}
    };

    @Override
    public void init(FilterConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        // If the user is not authenticated, skip this filter
        String token = request.getHeader("Authorization");
        System.out.println("Authorization filter: " + request.getRequestURI());
        if (token == null || !token.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }
    
        token = token.substring(7); // Remove "Bearer " prefix
    
        String[] urlParts = request.getRequestURI().replaceFirst(request.getContextPath(), "").split("/");
    
        try {
            if (jwtTokenProvider.validateToken(token)) {
                // Check if the user is logged in
                if (!jwtTokenProvider.isUserLoggedIn(token)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "User is not logged in.");
                    return;
                }
    
                String userId = jwtTokenProvider.getClaimsFromToken(token).getSubject();
    
                // Apply the filter logic
                if (Stream.of(RESOURCES_WITH_AUTHORIZATION).anyMatch(pattern -> matchRequest(request, urlParts, pattern))) {
                    if (urlParts.length > 1 && urlParts[1].equals(userId)) {
                        chain.doFilter(request, response);
                    } else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have access to this resource.");
                    }
                    return;
                }
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid token.");
            return;
        }
    
        // Continue the filter chain for other requests
        chain.doFilter(request, response);
    }

    private boolean matchRequest(HttpServletRequest request, String[] urlParts, String[] pattern) {
        if (!request.getMethod().equalsIgnoreCase(pattern[0])) {
            return false;
        }
        if (urlParts.length < 2 || !urlParts[0].equals(pattern[1])) {
            return false;
        }
        return pattern[2].equals("*") || (urlParts.length > 1 && urlParts[1].equals(pattern[2]));
    }
}