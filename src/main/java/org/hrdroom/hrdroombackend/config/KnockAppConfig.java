package org.hrdroom.hrdroombackend.config;

import app.knock.api.client.KnockClient;
import app.knock.api.client.okhttp.KnockOkHttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class KnockAppConfig {

    @Value("${KNOCK_API_KEY}")
    private String apiKey;

    @Value("${KNOCK_BASE_URL:https://api.knock.app}")
    private String baseUrl;

    @Bean
    public KnockClient knockClient() {
        String trimmedKey = (apiKey != null) ? apiKey.trim() : "";
        
        if (trimmedKey.isEmpty()) {
            log.error("KNOCK_API_KEY is not set! Knock notifications will fail.");
        } else {
            String maskedKey = trimmedKey.substring(0, Math.min(trimmedKey.length(), 7)) + "...";
            log.info("Knock API Key loaded (starting with: {})", maskedKey);
        }

        KnockOkHttpClient.Builder builder = KnockOkHttpClient.builder()
                .apiKey(trimmedKey);

        // Only override baseUrl if it's explicitly set to something other than the default US URL
        if (baseUrl != null && !baseUrl.isBlank() && !baseUrl.equals("${KNOCK_BASE_URL}")) {
            String sanitizedBaseUrl = baseUrl.trim();
            if (sanitizedBaseUrl.endsWith("/")) {
                sanitizedBaseUrl = sanitizedBaseUrl.substring(0, sanitizedBaseUrl.length() - 1);
            }
            
            // If it's the EU region or a custom proxy, set it. 
            // If it's the standard US URL, let the SDK handle it to avoid path construction bugs.
            if (!sanitizedBaseUrl.contains("api.knock.app") || sanitizedBaseUrl.contains("api.eu.knock.app")) {
                log.info("Setting custom Knock base URL: {}", sanitizedBaseUrl);
                builder.baseUrl(sanitizedBaseUrl);
            } else {
                log.info("Using default Knock base URL (US region)");
            }
        } else {
            log.info("Using default Knock base URL (US region)");
        }

        return builder.build();
    }
}
