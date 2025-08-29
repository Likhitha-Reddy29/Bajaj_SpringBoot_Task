package com.example.bfhl;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@SpringBootApplication
@EnableConfigurationProperties(BfhlProps.class)
public class BfhlJavaQualifierApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();
    private final BfhlProps props;
    private final SubmissionRepository repo;

    public BfhlJavaQualifierApplication(BfhlProps props, SubmissionRepository repo) {
        this.props = props;
        this.repo = repo;
    }

    public static void main(String[] args) {
        SpringApplication.run(BfhlJavaQualifierApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("== BFHL Qualifier boot sequence ==");

        // 1) Generate webhook
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        GenerateWebhookRequest req = new GenerateWebhookRequest(props.getName(), props.getRegNo(), props.getEmail());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(req, headers);

        GenerateWebhookResponse genResp;
        try {
            ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
                    generateUrl, HttpMethod.POST, entity, GenerateWebhookResponse.class);
            genResp = response.getBody();
            if (genResp == null) throw new IllegalStateException("Empty response from generateWebhook");
            System.out.println("Webhook generated: " + genResp.webhook());
            System.out.println("Access token acquired (masked): " + mask(genResp.accessToken()));
        } catch (RestClientException e) {
            System.err.println("Failed to call generateWebhook: " + e.getMessage());
            return;
        }

        // 2) Decide which SQL to send based on regNo last two digits
        String digits = props.getRegNo().replaceAll("\\D", "");
        if (digits.isEmpty()) {
            System.err.println("regNo has no digits; cannot decide question.");
            return;
        }
        int lastTwo = Integer.parseInt(digits.substring(Math.max(0, digits.length() - 2)));
        boolean isOdd = (lastTwo % 2 == 1);
	String finalQuery = isOdd ? props.getSolutionOdd() : props.getSolutionEven();

        if (finalQuery == null || finalQuery.isBlank()) {
            System.err.println("Final SQL query is blank. Fill bfh.solutionOdd and bfh.solutionEven in application.yml.");
            return;
        }

        // 3) Submit solution to webhook URL using JWT in Authorization
        String webhookUrl = genResp.webhook();
        if (webhookUrl == null || webhookUrl.isBlank()) {
            webhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
        }

        HttpHeaders subHeaders = new HttpHeaders();
        subHeaders.setContentType(MediaType.APPLICATION_JSON);
        // Per the spec, use the token as-is in the Authorization header (no Bearer prefix)
        subHeaders.set("Authorization", genResp.accessToken());

        SubmissionRequest submitBody = new SubmissionRequest(finalQuery);
        HttpEntity<SubmissionRequest> submitEntity = new HttpEntity<>(submitBody, subHeaders);

        int status = 0;
        String respBody = "";
        try {
            ResponseEntity<String> submitResponse = restTemplate.exchange(
                    webhookUrl, HttpMethod.POST, submitEntity, String.class);
            status = submitResponse.getStatusCode().value();
            respBody = submitResponse.getBody();
            System.out.println("Submission response: HTTP " + status);
            System.out.println(respBody);
        } catch (RestClientException e) {
            System.err.println("Failed to submit solution: " + e.getMessage());
        }

        // 4) Store the attempt in H2
        Submission sub = new Submission();
        sub.setRegNo(props.getRegNo());
        sub.setPickedQuestion(isOdd ? "ODD->Q1" : "EVEN->Q2");
        sub.setFinalQuery(finalQuery);
        sub.setWebhookUrl(webhookUrl);
        sub.setAccessTokenMasked(mask(genResp.accessToken()));
        sub.setHttpStatus(status);
        sub.setResponseBody(respBody);
        sub.setCreatedAt(LocalDateTime.now());
        repo.save(sub);

        System.out.println("Saved submission to H2. You can inspect via H2 console at /h2-console while app runs.");
        System.out.println("== Done ==");
    }

    private static String mask(String token) {
        if (token == null || token.length() < 8) return "****";
        return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
    }
}
