package org.example.backend.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.backend.exceptions.JwtAuthenticationEntryPoint;
import org.example.backend.services.JwtUserDetailsService;
import org.example.backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;


import java.io.IOException;
import java.util.Map;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        final String requestTokenHeader = request.getHeader("Authorization");
        Integer userId = null;
        String jwtToken = null;
        Map<String, Object> claims = null;

        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                jwtUtils.verifyToken(jwtToken);
                claims = jwtUtils.getJWTClaimsSet(jwtToken);

                if (jwtUtils.isExpired(claims) || !"ACCESS_TOKEN".equals(claims.get("typ"))
                        || !jwtUtils.isValidClaims(claims)) {
                    jwtAuthenticationEntryPoint.commence(
                            request, response,
                            new BadCredentialsException("JWT token invalid or expired"));
                    return; // stop filter chain
                }

                userId = ((Number) claims.get("uid")).intValue();

            } catch (Exception e) {
                jwtAuthenticationEntryPoint.commence(
                        request, response,
                        new BadCredentialsException("JWT verification failed: " + e.getMessage()));
                return;
            }
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (userId != null && authentication == null) {
            UserDetails userDetails = this.jwtUserDetailsService.loadUserById(userId);
            if (userDetails == null || !userDetails.getUsername().equals(claims.get("sub"))) {
                jwtAuthenticationEntryPoint.commence(
                        request, response,
                        new BadCredentialsException("Invalid JWT Token"));
                return;
            }
            UsernamePasswordAuthenticationToken upAuthToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
            upAuthToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(upAuthToken);
        }

        chain.doFilter(request, response);
    }
}

