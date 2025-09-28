package org.example.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entity.CohereRequest;
import org.example.entity.CohereResponse;
import org.example.exception.JsonMappingException;
import org.example.exception.SendingRequestException;
import org.example.util.TranslationProvider;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Collectors;

public class CohereApiClient implements TranslationProvider {
    private final String apiKey;

    public CohereApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        ObjectMapper mapper = new ObjectMapper();
        CohereRequest body = CohereRequest.builder()
                .model("command-a-03-2025")
                .messages(List.of(CohereRequest.Message.builder()
                        .role("user").content(String.format("Can you translate text \"%s\" to language \"%s\"." +
                                        "In response just give translated text, without any additional words from your side.",
                                text, targetLanguage)).build()))
                .build();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .uri(URI.create("https://api.cohere.com/v2/chat"))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "bearer " + apiKey)
                    .build();

            HttpResponse<String> response = HttpClientObject.getInstance().send(request, HttpResponse.BodyHandlers.ofString());
            return ResponseHandler.handleCohereResponse(response, CohereResponse.class).getMessage().getContent()
                    .stream().map(CohereResponse.Message.Content::getText).collect(Collectors.joining());
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException("Incorrect Cohere request structure: " + ex.getMessage());
        } catch (IOException ex) {
            throw new SendingRequestException("Cohere request failed: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SendingRequestException("Cohere request failed: " + ex.getMessage());
        }
    }
}
