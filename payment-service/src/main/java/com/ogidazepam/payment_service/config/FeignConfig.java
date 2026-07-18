package com.ogidazepam.payment_service.config;

import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {

        return template -> {

            String requestId = MDC.get("requestId");

            if (requestId != null) {
                template.header("X-Request-Id", requestId);
            }
        };
    }
}
