package com.udhayanidhi.careeragentmcp;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FitlyClient {

    private final RestClient restClient;
    private final String email;
    private final String password;

    public FitlyClient(@Value("${fitly.base-url}") String baseUrl,
                       @Value("${fitly.email:}") String email,
                       @Value("${fitly.password:}") String password) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.email = email;
        this.password = password;
    }

    // Log in and get the visitor badge (token)
    private String login() {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Fitly login is not set. Set FITLY_EMAIL and FITLY_PASSWORD.");
        }
        Map<String, Object> response = restClient.post()
                .uri("/api/auth/login")
                .body(Map.of("email", email, "password", password))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        return (String) response.get("token");
    }

    // List the resumes saved in the demo account
    public List<Map<String, Object>> listResumes() {
        String token = login();
        return restClient.get()
                .uri("/api/resumes")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
    }

    // Match a saved resume with a saved job
    public Map<String, Object> match(long resumeId, long jobId) {
        return doMatch(login(), resumeId, jobId);
    }

    // Save a new job from text, then match it with a saved resume
    public Map<String, Object> matchWithJobText(long resumeId, String title, String company, String description) {
        String token = login();
        Map<String, Object> job = restClient.post()
                .uri("/api/jobs")
                .header("Authorization", "Bearer " + token)
                .body(Map.of("title", title, "company", company, "description", description))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        long jobId = ((Number) job.get("id")).longValue();
        return doMatch(token, resumeId, jobId);
    }

    private Map<String, Object> doMatch(String token, long resumeId, long jobId) {
        return restClient.post()
                .uri("/api/matches")
                .header("Authorization", "Bearer " + token)
                .body(Map.of("resumeId", resumeId, "jobId", jobId))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}