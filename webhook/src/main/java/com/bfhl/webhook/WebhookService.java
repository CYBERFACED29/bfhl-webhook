package com.bfhl.webhook;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@Service
public class WebhookService {

    @Value("${student.name}")
    private String name;

    @Value("${student.regNo}")
    private String regNo;

    @Value("${student.email}")
    private String email;

    @PostConstruct
    public void init() {
        generateWebhook();
    }

    private void generateWebhook() {
        RestTemplate restTemplate = new RestTemplate();

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("regNo", regNo);
        body.put("email", email);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA",
            body,
            Map.class
        );

        Map responseBody = response.getBody();
        String webhookUrl = (String) responseBody.get("webhook");
        String accessToken = (String) responseBody.get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        submitAnswer(webhookUrl, accessToken);
    }

    private void submitAnswer(String webhookUrl, String accessToken) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME ORDER BY e1.EMP_ID DESC");

        HttpEntity<Map> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
            webhookUrl,
            request,
            String.class
        );

        System.out.println("Submission response: " + response.getBody());
    }
}