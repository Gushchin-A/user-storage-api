package com.example.andrei.gushchin.config;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.UserClientLoggingInterceptor;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class HttpClientConfig {
    private static final Duration CLIENT_TIMEOUT = Duration.ofSeconds(1);

    @Bean
    public UserClient userClient(
            @Value("${client.user.base-url}") String baseUrl,
            UserClientLoggingInterceptor userClientLoggingInterceptor) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor(userClientLoggingInterceptor)
                .requestFactory(clientHttpRequestFactory())
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(UserClient.class);
    }

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CLIENT_TIMEOUT);
        factory.setReadTimeout(CLIENT_TIMEOUT);

        return factory;
    }
}
