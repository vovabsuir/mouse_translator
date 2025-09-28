package org.example.web;

import org.example.entity.FtResponse;
import org.example.exception.SendingRequestException;
import org.example.util.TranslationProvider;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class FtApiClient implements TranslationProvider {
    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        String uri;
        if (sourceLanguage.equals("auto")) {
            uri = String.format("https://ftapi.pythonanywhere.com/translate?dl=%s&text=%s",
                    targetLanguage, URLEncoder.encode(text, StandardCharsets.UTF_8));
        } else {
            uri = String.format("https://ftapi.pythonanywhere.com/translate?sl=%s&dl=%s&text=%s",
                    sourceLanguage, targetLanguage, URLEncoder.encode(text, StandardCharsets.UTF_8));
        }

        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(uri))
                .build();

        try {
            HttpResponse<String> response = HttpClientObject.getInstance().send(request, HttpResponse.BodyHandlers.ofString());
            return ResponseHandler.handleFtApiResponse(response, FtResponse.class).getText();
        } catch (IOException ex) {
            throw new SendingRequestException(ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SendingRequestException(ex.getMessage());
        }
    }
}
