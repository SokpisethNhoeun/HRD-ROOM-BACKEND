package org.hrdroom.hrdroombackend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.response.AuthErrorCode;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class JwtEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        String message = "Authentication is required to access this resource.",
                code = AuthErrorCode.UNAUTHORIZED.name();

        if (authException.getCause() instanceof JwtValidationException jwtValidationException) {
            boolean isExpired = jwtValidationException.getErrors()
                    .stream()
                    .anyMatch(error -> error.getDescription() != null
                            && error.getDescription().toLowerCase().contains("expired"));

            if (isExpired) {
                message = "Token is invalid or expired. Please try to login again.";
                code = AuthErrorCode.INVALID_TOKEN.name();
            }
        }

        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .message(message)
                .payload(null)
                .status(HttpStatus.UNAUTHORIZED.value())
                .code(code.equals(AuthErrorCode.UNAUTHORIZED.name())
                        ? AuthErrorCode.UNAUTHORIZED.name()
                        : AuthErrorCode.INVALID_TOKEN.name())
                .isSuccess(false)
                .timestamp(Instant.now())
                .errors(null)
                .path(request.getRequestURI())
                .build();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);;
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), apiResponse);
    }
}
