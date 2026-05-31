package com.healthcare.client;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FeignErrorDecoder implements ErrorDecoder {

    private static final Logger log = LoggerFactory.getLogger(FeignErrorDecoder.class);
    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        log.warn("Feign request failed for {} status={}", methodKey, response.status());
        if (response.status() == 404) {
            return new IllegalArgumentException("Remote resource not found: " + methodKey);
        }
        if (response.status() >= 500) {
            return new IllegalStateException("Remote service failure: " + methodKey);
        }
        return defaultDecoder.decode(methodKey, response);
    }
}

