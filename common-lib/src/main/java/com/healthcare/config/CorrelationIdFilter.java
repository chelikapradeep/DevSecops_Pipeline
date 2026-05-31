package com.healthcare.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String TRACEPARENT_HEADER = "traceparent";
    public static final String TRACESTATE_HEADER = "tracestate";
    public static final String AUTHORIZATION_HEADER = "Authorization";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String correlationId = Optional.ofNullable(httpRequest.getHeader(CORRELATION_ID_HEADER))
                .filter(StringUtils::hasText)
                .orElse(UUID.randomUUID().toString());

        MDC.put(CORRELATION_ID_HEADER, correlationId);
        httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);

        String traceparent = httpRequest.getHeader(TRACEPARENT_HEADER);
        if (StringUtils.hasText(traceparent)) {
            MDC.put(TRACEPARENT_HEADER, traceparent);
        }

        String tracestate = httpRequest.getHeader(TRACESTATE_HEADER);
        if (StringUtils.hasText(tracestate)) {
            MDC.put(TRACESTATE_HEADER, tracestate);
        }

        String authorization = httpRequest.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(authorization)) {
            MDC.put(AUTHORIZATION_HEADER, authorization);
        }

        log.debug("Incoming request correlationId={} traceparent={} tracestate={} authorizationPresent={}", correlationId, traceparent, tracestate, authorization != null);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(CORRELATION_ID_HEADER);
            MDC.remove(TRACEPARENT_HEADER);
            MDC.remove(TRACESTATE_HEADER);
            MDC.remove(AUTHORIZATION_HEADER);
        }
    }
}

