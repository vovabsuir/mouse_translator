package org.example.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entity.DeepLResponse;
import org.example.exception.JsonMappingException;
import org.example.exception.SendingRequestException;
import org.example.util.TranslationProvider;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DeepLApiClient implements TranslationProvider {
    private final String apiKey;

    public DeepLApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, String> body = new HashMap<>();
        body.put("text", text);
        if (!sourceLanguage.equals("auto")) body.put("source_lang", sourceLanguage);
        body.put("target_lang", targetLanguage);
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException("Incorrect request body structure: " + ex.getMessage());
        }

        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(URI.create("https://api.deepl.com/v2/translate"))
                .header("Authorization", "DeepL-Auth-Key " + apiKey)
                .header("Content-Type", "application/json")
                .build();

        try {
            HttpResponse<String> response = HttpClientObject.getInstance().send(request, HttpResponse.BodyHandlers.ofString());
            return ResponseHandler.handleDeepLApiResponse(response, DeepLResponse.class)
                    .getTranslations().stream().map(DeepLResponse.Data::getText)
                    .collect(Collectors.joining());
        } catch (IOException ex) {
            throw new SendingRequestException(ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SendingRequestException(ex.getMessage());
        }
    }
}
