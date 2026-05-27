package com.example.testlangdemo;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiController {

    @PostMapping(path = "/api/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> login(@RequestBody Map<String, Object> payload) {
        // Minimal login handler; request body is ignored beyond structural validation.
        return Map.of("token", "dummy-token-123");
    }

    @GetMapping(path = "/api/users/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> getUser(@PathVariable("id") String id) {
        int numericId;
        try {
            numericId = Integer.parseInt(id);
        } catch (NumberFormatException ex) {
            // If the id is not numeric, fall back to the original string form.
            return Map.of(
                    "id", id,
                    "username", "admin"
            );
        }
        return Map.of(
                "id", numericId,
                "username", "admin"
        );
    }

    @GetMapping(path = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> searchUsers(@RequestParam("query") String query) {
        List<Map<String, Object>> results = List.of(
                Map.of(
                        "id", 1,
                        "username", query
                )
        );
        return Map.of(
                "results", results,
                "count", results.size()
        );
    }

    @PutMapping(path = "/api/users/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable("id") String id,
                                                          @RequestBody Map<String, Object> body) {
        String role = body != null && body.containsKey("role") ? String.valueOf(body.get("role")) : "UNKNOWN";
        String email = body != null && body.containsKey("email") ? String.valueOf(body.get("email")) : "";

        Map<String, Object> responseBody = Map.of(
                "updated", true,
                "role", role,
                "email", email
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .header("X-App", "TestLangDemo")
                .body(responseBody);
    }

    @DeleteMapping(path = "/api/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") String id) {
        return ResponseEntity.noContent()
                .header("X-App", "TestLangDemo")
                .build();
    }
}
