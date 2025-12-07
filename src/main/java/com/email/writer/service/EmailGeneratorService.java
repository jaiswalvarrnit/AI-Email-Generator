package com.email.writer.service;

import com.email.writer.entity.EmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class EmailGeneratorService {

    private final WebClient webClient;

    // Add meta information map
    private static final Map<String, String> META_INFO = Map.of(
            "Total Experience", "2.9 years",
            "Relevant Experience", "2.9 years (Java, Spring Boot, React, Azure, Kafka, SQL)",
            "Notice Period", "60 days",
            "Current Company", "Societe Generale",
            "Current Location", "Bengaluru"
    );

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public EmailGeneratorService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String generateEmailResponse(EmailRequest emailRequest){
        // Build the prompt
        String prompt = buildPrompt(emailRequest);
    // Craft the request structure
        /*
        {
            "contents": [
                {
                    "parts": [
                        {
                            "text": "<PROMPT_TEXT>"
                        }
                    ]
                }
            ]
        }
        */

        Map<String,Object> requestMap = Map.of(
                "contents", new Object[]{
                        Map.of(
                                "parts",new Object[]{
                                        Map.of(
                                                "text",prompt
                                        )
                                }
                        )
        }
        );



        // Do Request and Get response

        String response = webClient.post()
                .uri(geminiApiUrl + "?key=" + geminiApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestMap)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        //Extract and Return Response
        return extractResponse(response);
    }

    private String extractResponse(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            return "Error processing request: " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        String emailBody = emailRequest.getEmailBody();
        if(emailBody.toLowerCase().contains("job") || emailBody.toLowerCase().contains("opportunity")){
            return generateJobApplicationResponse(emailBody);
        }
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a emailResponse for the email body below!");
        prompt.append(emailBody);
        if(emailRequest.getRequestTone() != null || !emailRequest.getRequestTone().isEmpty()){
            prompt.append("! Keep the response in ").append(emailRequest.getRequestTone()).append("Tone");
        }
        return prompt.toString();
    }

    private String generateJobApplicationResponse(String emailBody) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a emailResponse for the email body below!");
        prompt.append("Just confirm if this email is a Job Opportunity!");
        prompt.append(" Please use the below MetaData to fill the information for this Job Opportunity:\n");
        // Add meta info as key-value pairs
        META_INFO.forEach((key, value) -> prompt.append(key).append(": ").append(value).append("\n"));
        prompt.append(emailBody);
        return prompt.toString();
    }
}
