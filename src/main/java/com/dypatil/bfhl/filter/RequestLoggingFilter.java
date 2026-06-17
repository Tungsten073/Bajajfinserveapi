package com.dypatil.bfhl.filter;

import com.dypatil.bfhl.constants.AppConstants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * Servlet filter that logs structured request/response metadata for every HTTP call.
 * Registered via {@code @WebFilter} + {@code @ServletComponentScan} on the application class.
 *
 * Logs on entry:
 *   - Request ID (from X-Request-Id header)
 *   - HTTP method
 *   - Endpoint URI
 *
 * Logs on exit:
 *   - HTTP response status
 *   - Total processing time in milliseconds
 */
@Slf4j
@WebFilter(urlPatterns = "/*")
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  httpRequest  = (HttpServletRequest)  servletRequest;
        HttpServletResponse httpResponse = (HttpServletResponse) servletResponse;

        String requestId = httpRequest.getHeader(AppConstants.HEADER_REQUEST_ID);
        String method    = httpRequest.getMethod();
        String uri       = httpRequest.getRequestURI();
        long   startTime = System.currentTimeMillis();

        log.info("→ Incoming request | method={} uri={} requestId={}", method, uri, requestId);

        try {
            chain.doFilter(servletRequest, servletResponse);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            int  status     = httpResponse.getStatus();
            log.info("← Outgoing response | method={} uri={} status={} durationMs={} requestId={}",
                    method, uri, status, durationMs, requestId);
        }
    }
}
