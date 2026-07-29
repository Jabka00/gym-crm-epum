package com.epam.gymcrm.web.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.UUID;

@Slf4j
public class RestCallLoggingInterceptor implements HandlerInterceptor {

    static final String MDC_KEY = "transactionId";
    static final String HEADER = "X-Transaction-Id";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String transactionId = UUID.randomUUID().toString();
        MDC.put(MDC_KEY, transactionId);
        response.setHeader(HEADER, transactionId);

        log.info("REST call started: {} {} params={}",
                request.getMethod(),
                endpoint(request),
                request.getParameterMap().keySet());
        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex) {
        try {
            if (ex != null) {
                log.info("REST call finished: {} {} status={} error={}",
                        request.getMethod(), endpoint(request), response.getStatus(), ex.getMessage());
            } else {
                log.info("REST call finished: {} {} status={}",
                        request.getMethod(), endpoint(request), response.getStatus());
            }
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private static String endpoint(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern != null ? pattern.toString() : "[unresolved]";
    }
}
