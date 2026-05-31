package com.example.observability.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

public class XTraceIdFilter extends OncePerRequestFilter {
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/actuator/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String traceId = request.getHeader(XTraceIdContext.HEADER_NAME);
        if (!StringUtils.hasText(traceId)) {
            response.sendError(HttpStatus.BAD_REQUEST.value(), XTraceIdContext.HEADER_NAME + " header is required");
            return;
        }

        XTraceIdContext.set(traceId);
        MDC.put(XTraceIdContext.MDC_KEY, traceId);
        response.setHeader(XTraceIdContext.HEADER_NAME, traceId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(XTraceIdContext.MDC_KEY);
            XTraceIdContext.clear();
        }
    }
}
