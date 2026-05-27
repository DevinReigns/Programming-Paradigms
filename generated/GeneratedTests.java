package dsl.generated;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class GeneratedTests {

    private static final String BASE = "http://localhost:8080";
    private static Map<String, String> DEFAULT_HEADERS;
    private static HttpClient client;

    @BeforeAll
    static void setup() {
        DEFAULT_HEADERS = new LinkedHashMap<>();
        DEFAULT_HEADERS.put("Accept", "application/json");
        DEFAULT_HEADERS.put("Authorization", "Bearer static-token-123");
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    private static String resolveUrl(String path) {
        if (path.startsWith("/")) {
            return BASE + path;
        }
        return path;
    }

    @Test
    void test_1_loginreturnstoken() throws Exception {
        HttpResponse<String> response = null;
        {
            Map<String, String> headers = new LinkedHashMap<>();
            headers.putAll(DEFAULT_HEADERS);
            headers.put("Content-Type", "application/json");
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(resolveUrl("/api/login")))
                    .timeout(Duration.ofSeconds(10));
            headers.forEach(requestBuilder::header);
            requestBuilder.POST(HttpRequest.BodyPublishers.ofString("{ \"username\": \"sarah\", \"password\": \"p@ssw0rd\" }"));
            response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        }

        Assertions.assertEquals(200, response.statusCode(), "Expected status 200 in test \'LoginReturnsToken\'");

        {
            String headerValue = response.headers().firstValue("Content-Type").orElse("");
            Assertions.assertTrue(headerValue.contains("json"), "Expected header \'Content-Type\' to contain \'json\' in test \'LoginReturnsToken\'");
        }

        Assertions.assertTrue(response.body().contains("\"token\""), "Expected body to contain \'\"token\"\' in test \'LoginReturnsToken\'");

    }

    @Test
    void test_2_fetchcurrentuser() throws Exception {
        HttpResponse<String> response = null;
        {
            Map<String, String> headers = new LinkedHashMap<>();
            headers.putAll(DEFAULT_HEADERS);
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(resolveUrl("/api/users/42")))
                    .timeout(Duration.ofSeconds(10));
            headers.forEach(requestBuilder::header);
            requestBuilder.GET();
            response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        }

        Assertions.assertEquals(200, response.statusCode(), "Expected status 200 in test \'FetchCurrentUser\'");

        {
            String headerValue = response.headers().firstValue("Content-Type").orElse("");
            Assertions.assertTrue(headerValue.contains("json"), "Expected header \'Content-Type\' to contain \'json\' in test \'FetchCurrentUser\'");
        }

        Assertions.assertTrue(response.body().contains("\"id\":42"), "Expected body to contain \'\"id\":42\' in test \'FetchCurrentUser\'");

    }

}
