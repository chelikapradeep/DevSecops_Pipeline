package com.healthcare.client;

import com.healthcare.config.CorrelationIdFilter;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor correlationIdRequestInterceptor() {
        return template -> {
            String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_HEADER);
            if (correlationId != null) {
                template.header(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId);
            }
        };
    }

    @Bean
    public RequestInterceptor traceContextRequestInterceptor() {
        return template -> {
            String traceparent = MDC.get(CorrelationIdFilter.TRACEPARENT_HEADER);
            if (traceparent != null) {
                template.header(CorrelationIdFilter.TRACEPARENT_HEADER, traceparent);
            }
            String tracestate = MDC.get(CorrelationIdFilter.TRACESTATE_HEADER);
            if (tracestate != null) {
                template.header(CorrelationIdFilter.TRACESTATE_HEADER, tracestate);
            }
            String authorization = MDC.get(CorrelationIdFilter.AUTHORIZATION_HEADER);
            if (authorization != null) {
                template.header(CorrelationIdFilter.AUTHORIZATION_HEADER, authorization);
            }
        };
    }

    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return new FeignErrorDecoder();
    }
}

