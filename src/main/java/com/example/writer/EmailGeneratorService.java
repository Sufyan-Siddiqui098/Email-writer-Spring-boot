package com.example.writer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.sql.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmailGeneratorService {
    private final WebClient webClient;
    @Value("${gemini.api.url}")
    private String url;
    @Value("${gemini.api.key}")
    private String apiKey;

    public EmailGeneratorService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String generateEmailContent(EmailRequest emailRequest){

        // Prompt
        String prompt = buildPrompt(emailRequest);

        // Request body
        Map<String, Object> requestBody= Map.of(
                "contents",  List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ));
        // Make a request
        String response = webClient.post()
                .uri(url)
                .header("Content-type", "application/json")
                .header("x-goog-api-key", apiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();


        // return a response
        return extractResponse(response);


    }

    private String extractResponse(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);

            return rootNode
                    .get("candidates")
                    .get(0)
                    .get("content")
                    .get("parts")
                    .get(0)
                    .get("text")
                    .asText();

        } catch (Exception e) {
            return "Error processing reqeuest : " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Write a professional email reply for the following content. Do not generate the subject.");
        prompt.append(emailRequest.getContent());
        if(emailRequest.getTone() != null && !emailRequest.getContent().isEmpty()){
            prompt.append("Use a ").append(emailRequest.getTone()).append(" tone.");
        }
        prompt.append("\nOriginal Content: \n");
        prompt.append(emailRequest.getContent());
        return prompt.toString();
    }

}
