package com.epam.gymcrm.web.interceptor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;

class RestCallLoggingInterceptorTest {

    private final RestCallLoggingInterceptor interceptor = new RestCallLoggingInterceptor();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldSetTransactionIdAndClearAfterRequest() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/training-types");
        request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/training-types");
        MockHttpServletResponse response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());
        assertThat(response.getHeader(RestCallLoggingInterceptor.HEADER)).isNotBlank();
        assertThat(MDC.get(RestCallLoggingInterceptor.MDC_KEY)).isEqualTo(response.getHeader(RestCallLoggingInterceptor.HEADER));

        interceptor.afterCompletion(request, response, new Object(), null);
        assertThat(MDC.get(RestCallLoggingInterceptor.MDC_KEY)).isNull();
    }

    @Test
    void shouldClearMdcWhenRequestFails() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/trainings");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(500);

        interceptor.preHandle(request, response, new Object());
        interceptor.afterCompletion(request, response, new Object(), new RuntimeException("boom"));

        assertThat(MDC.get(RestCallLoggingInterceptor.MDC_KEY)).isNull();
    }

    @Test
    void shouldUseUnresolvedEndpointWhenPatternMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/unknown");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(interceptor.preHandle(request, response, new Object())).isTrue();
        interceptor.afterCompletion(request, response, new Object(), null);

        assertThat(MDC.get(RestCallLoggingInterceptor.MDC_KEY)).isNull();
    }
}
