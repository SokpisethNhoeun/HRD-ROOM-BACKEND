package org.hrdroom.hrdroombackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.builder().build();
    }

    @Bean
    @ConditionalOnExpression("'${gemini.api-key:}' != ''")
    public WebClient geminiWebClient(@Value("${gemini.base-url}") String geminiBaseUrl) {
        return WebClient.builder()
                .baseUrl(geminiBaseUrl)
                .build();
    }
}
