package com.example.observability.common;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

@Configuration
public class TraceCommonConfiguration {
    @Bean
    FilterRegistrationBean<XTraceIdFilter> xTraceIdFilter() {
        FilterRegistrationBean<XTraceIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new XTraceIdFilter());
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Bean
    WebClientCustomizer xTraceIdWebClientCustomizer() {
        return builder -> builder.filter(propagateXTraceId());
    }

    private ExchangeFilterFunction propagateXTraceId() {
        return (request, next) -> {
            String traceId = XTraceIdContext.get();
            if (traceId == null) {
                return next.exchange(request);
            }

            ClientRequest tracedRequest = ClientRequest.from(request)
                    .header(XTraceIdContext.HEADER_NAME, traceId)
                    .build();
            return next.exchange(tracedRequest);
        };
    }
}
