package com.example.trajeco.filter;

import com.example.trajeco.util.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpFilter;







import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
@Order(1)
@WebFilter
public class AuthenticationFilter extends HttpFilter {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        
        String url = request.getRequestURI().replaceFirst(request.getContextPath(), "");

        
        String method = request.getMethod();

        // Exclude routes under /map/* and POST /users
        if (url.equals("/users/login") || url.equals("/users/login/google")
        || url.startsWith("/map/") || (url.equals("/users") && method.equals("POST"))
        || (url.equals("/emissions") && method.equals("GET"))
            ) {
                    System.out.println("Skipping authentication for URL: " + url);
            chain.doFilter(request, response);
            return;
        }

        // Verify JWT token for other routes
        System.out.println("Verifying authentication for URL: " + url);
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // Remove "Bearer " prefix
            try {
                if (jwtTokenProvider.validateToken(token)) {
                    Claims claims = jwtTokenProvider.getClaimsFromToken(token);
                    request.setAttribute("user", claims.getSubject());
                    chain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token.");
                return;
            }
        }

        // Block requests without a valid token
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
    }
}