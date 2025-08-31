package org.example.backend.filters;

// โค้ดที่แก้ไข
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.backend.entities.AuthUserDetail;
import org.example.backend.exceptions.JwtAuthenticationEntryPoint;
import org.example.backend.services.JwtUserDetailsService;
import org.example.backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
    // ไม่จำเป็นต้องใช้ JwtAuthenticationEntryPoint ที่นี่
    // @Autowired
    // private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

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
                System.out.println("Before verify");
                jwtUtils.verifyToken(jwtToken);
                claims = jwtUtils.getJWTClaimsSet(jwtToken);
                System.out.println("After verify");
                // โยน ResponseStatusException เพื่อให้ Spring จัดการ
                System.out.println("Before check");
                if (jwtUtils.isExpired(claims) || !"ACCESS_TOKEN".equals(claims.get("typ"))
                        || !jwtUtils.isValidClaims(claims)) {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "1 Invalid JWT access token");
                }

                userId = ((Number) claims.get("id")).intValue();

            } catch (Exception e) {
                // โยน Exception เพื่อให้ Spring Security เป็นผู้จัดการ
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "2 JWT verification failed: " + e.getMessage());
            }
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (userId != null && authentication == null) {
            UserDetails userDetails = this.jwtUserDetailsService.loadUserById(userId);
            if (userDetails == null || !((AuthUserDetail) userDetails).getEmail().equals(claims.get("email"))) {
                // โยน Exception เพื่อให้ Spring Security เป็นผู้จัดการ
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "3 Invalid JWT Token");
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
