package com.example.andrei.gushchin.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserClientLoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        if (log.isInfoEnabled()) {
            log.info("Outgoing request: {} {}", request.getMethod(), request.getURI());
            log.info("Outgoing headers: {}", request.getHeaders());
            log.info("Outgoing body: {}", new String(body, StandardCharsets.UTF_8));
        }

        ClientHttpResponse response = execution.execute(request, body);
        if (log.isInfoEnabled()) {
            log.info("External response status: {}", response.getStatusCode());
        }

        return response;
    }
}
