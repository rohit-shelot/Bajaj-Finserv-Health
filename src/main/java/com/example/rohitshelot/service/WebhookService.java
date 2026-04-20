package com.example.rohitshelot.service;

import com.example.rohitshelot.model.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {

        String regNo = "ADT23SOCB0877"; 

        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        WebhookRequest request = new WebhookRequest(
                "Rohit Shelot",
                regNo,
                "itsrohitshelot@gmail.com"
        );

        WebhookResponse response = restTemplate.postForObject(
                url,
                request,
                WebhookResponse.class
        );

        if (response == null) {
            System.out.println("Failed to get webhook response");
            return;
        }

        String finalQuery = getFinalQuery(regNo);

        submitQuery(response.getWebhook(), response.getAccessToken(), finalQuery);
    }

    private String getFinalQuery(String regNo) {
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));

        if (lastTwoDigits % 2 == 0) {
            return getQuestion2Query();
        } else {
            return getQuestion1Query();
        }
    }

    private String getQuestion1Query() {
        return "SELECT * FROM table1;";
    }

    private String getQuestion2Query() {
        return "SELECT p.AMOUNT AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                "d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                "AND p.AMOUNT = (" +
                "SELECT MAX(AMOUNT) FROM PAYMENTS WHERE DAY(PAYMENT_TIME) <> 1" +
                ");";
    }

    private void submitQuery(String webhookUrl, String token, String query) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        SubmitRequest body = new SubmitRequest(query);

        HttpEntity<SubmitRequest> entity = new HttpEntity<>(body, headers);

        restTemplate.postForObject(webhookUrl, entity, String.class);

        System.out.println("Query submitted successfully!");
    }
}