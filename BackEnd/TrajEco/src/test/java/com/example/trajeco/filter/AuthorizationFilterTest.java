package com.example.trajeco.filter;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.example.trajeco.util.JwtTokenProvider;

import io.jsonwebtoken.Claims;

@ExtendWith(MockitoExtension.class)
class AuthorizationFilterTest {

    @InjectMocks
    private AuthorizationFilter authorizationFilter;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private Claims claims;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
    }

    @Test
    void doFilter_NoTokenProvided_ContinuesFilterChain() throws Exception {
        // No Authorization header
        authorizationFilter.doFilter(request, response, filterChain);
        // Verify that the filter chain continues
        assertThat(filterChain.getRequest()).isNotNull();
    }

    @Test
    void doFilter_InvalidTokenFormat_ContinuesFilterChain() throws Exception {
        request.addHeader("Authorization", "InvalidToken");
        authorizationFilter.doFilter(request, response, filterChain);
        assertThat(filterChain.getRequest()).isNotNull();
    }

    @Test
    void doFilter_InvalidToken_ReturnsForbidden() throws Exception {
        request.addHeader("Authorization", "Bearer invalidToken");
        when(jwtTokenProvider.validateToken("invalidToken")).thenThrow(new RuntimeException("Invalid token"));

        authorizationFilter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void doFilter_ValidTokenProtectedResourceUserIdMatches_ContinuesChain() throws Exception {
        request.setMethod("PUT");
        request.setRequestURI("/users/123");
        request.addHeader("Authorization", "Bearer validToken");

        when(jwtTokenProvider.validateToken("validToken")).thenReturn(true);
        when(jwtTokenProvider.getClaimsFromToken("validToken")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("123");

        authorizationFilter.doFilter(request, response, filterChain);

        assertThat(filterChain.getRequest()).isNotNull();
    }
}