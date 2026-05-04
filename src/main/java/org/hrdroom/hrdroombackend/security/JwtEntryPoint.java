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

        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .message("Authentication is required to access this resource.")
                .payload(null)
                .status(HttpStatus.UNAUTHORIZED.value())
                .code(AuthErrorCode.UNAUTHORIZED.name())
                .isSuccess(false)
                .timestamp(Instant.now())
                .errors(null)
                .path(request.getRequestURI())
                .build();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), apiResponse);
    }
}
