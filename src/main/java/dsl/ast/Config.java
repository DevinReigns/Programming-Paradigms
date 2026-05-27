package dsl.ast;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configuration block for TestLang++ programs.
 */
public final class Config {
    public static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private final String baseUrl;
    private final List<Header> defaultHeaders;

    public Config(String baseUrl, List<Header> defaultHeaders) {
        String resolvedBase = (baseUrl == null || baseUrl.isBlank()) ? DEFAULT_BASE_URL : baseUrl.trim();
        this.baseUrl = resolvedBase;
        this.defaultHeaders = List.copyOf(new ArrayList<>(Objects.requireNonNull(defaultHeaders, "defaultHeaders")));
    }

    public static Config defaultConfig() {
        return new Config(DEFAULT_BASE_URL, List.of());
    }

    public String baseUrl() {
        return baseUrl;
    }

    public List<Header> defaultHeaders() {
        return defaultHeaders;
    }

    public Config withBaseUrl(String newBaseUrl) {
        return new Config(newBaseUrl, defaultHeaders);
    }

    public Config withHeaders(List<Header> headers) {
        return new Config(baseUrl, headers);
    }
}
