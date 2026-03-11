package com.jobtrends.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * Job source backed by the Adzuna REST API.
 * Register for free at https://developer.adzuna.com to get app_id and app_key.
 * Set adzuna.enabled=true and supply credentials in application.properties to activate.
 */
@Component
public class AdzunaJobSource implements JobSource {

    private static final Logger log = LoggerFactory.getLogger(AdzunaJobSource.class);
    private static final String BASE_URL = "https://api.adzuna.com/v1/api/jobs/{country}/search/1";

    private final RestTemplate restTemplate;

    @Value("${adzuna.app-id:}")
    private String appId;

    @Value("${adzuna.app-key:}")
    private String appKey;

    @Value("${adzuna.country:us}")
    private String country;

    @Value("${adzuna.enabled:false}")
    private boolean enabled;

    public AdzunaJobSource(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String getName() {
        return "adzuna";
    }

    @Override
    public boolean isEnabled() {
        return enabled && !appId.isBlank() && !appKey.isBlank();
    }

    @Override
    @SuppressWarnings("unchecked")
    public int fetchCount(String keyword) {
        try {
            String url = UriComponentsBuilder.fromUriString(BASE_URL)
                    .queryParam("app_id", appId)
                    .queryParam("app_key", appKey)
                    .queryParam("what", keyword)
                    .queryParam("results_per_page", 1)
                    .buildAndExpand(country)
                    .toUriString();

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("count")) {
                return ((Number) response.get("count")).intValue();
            }
            log.warn("Adzuna response missing 'count' field for keyword '{}'", keyword);
        } catch (Exception e) {
            log.warn("Failed to fetch Adzuna count for keyword '{}': {}", keyword, e.getMessage());
        }
        return -1;
    }
}
