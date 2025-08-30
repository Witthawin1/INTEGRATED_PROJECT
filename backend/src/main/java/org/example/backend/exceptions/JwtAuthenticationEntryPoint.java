package org.example.backend.exceptions;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException, ServletException {

        response.setContentType("application/json");
        String path = request.getRequestURI();

        // แยกประเภท exception
        if (authException instanceof org.springframework.security.authentication.DisabledException) {
            // 403 Forbidden → user ยังไม่ activate
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().println("{\"message\":\"You need to activate your account before signing in.\"," +
                    "\"status\":403," +
                    "\"path\":\"" + path + "\"}");
        } else {
            // 401 Unauthorized → username/password ผิด หรือ JWT invalid
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("{\"message\":\"Unauthorized\"," +
                    "\"status\":401," +
                    "\"path\":\"" + path + "\"}");
        }

        response.getWriter().flush();
    }
}



