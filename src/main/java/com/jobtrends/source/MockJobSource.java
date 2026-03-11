package com.jobtrends.source;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * Mock job source for development and demo purposes.
 * Automatically activates when Adzuna is not configured.
 * Returns realistic-looking job counts with daily variation.
 */
@Component
public class MockJobSource implements JobSource {

    @Value("${adzuna.enabled:false}")
    private boolean adzunaEnabled;

    @Override
    public String getName() {
        return "mock";
    }

    @Override
    public boolean isEnabled() {
        return !adzunaEnabled;
    }

    @Override
    public int fetchCount(String keyword) {
        // Seed by keyword so the same keyword always starts from a similar baseline
        int base = switch (keyword.toLowerCase()) {
            case "java"   -> 45000;
            case "kotlin" -> 12000;
            case "scala"  -> 6000;
            case "groovy" -> 3000;
            default       -> 5000 + Math.abs(keyword.hashCode() % 10000);
        };
        // Add ±5% daily noise so charts show realistic variation
        Random rng = new Random(System.currentTimeMillis() / 86_400_000L + keyword.hashCode());
        int noise = (int) (base * 0.05 * (rng.nextDouble() * 2 - 1));
        return Math.max(0, base + noise);
    }
}
