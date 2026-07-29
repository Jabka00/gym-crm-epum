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
}
