package org.example.web;

import org.example.entity.LibreResponse;
import org.example.exception.SendingRequestException;
import org.example.util.TranslationProvider;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class LibreApiClient implements TranslationProvider {
    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        String data = "q="+ URLEncoder.encode(text, StandardCharsets.UTF_8) + "&source="
                + URLEncoder.encode(sourceLanguage, StandardCharsets.UTF_8) + "&api_key=unknown"
                + "&target="+ URLEncoder.encode(targetLanguage, StandardCharsets.UTF_8) + "&format=text";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://translate.fedilab.app/translate"))
                .POST(HttpRequest.BodyPublishers.ofString(data))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .build();
        try {
            HttpResponse<String> response = HttpClientObject.getInstance().send(request, HttpResponse.BodyHandlers.ofString());
            return ResponseHandler.handleLibreTranslateResponse(response, LibreResponse.class).getTranslatedText();
        } catch (IOException ex) {
            throw new SendingRequestException(ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SendingRequestException(ex.getMessage());
        }
    }
}
