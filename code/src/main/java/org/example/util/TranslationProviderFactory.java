package org.example.util;

import org.example.exception.UnknownException;
import org.example.web.CohereApiClient;
import org.example.web.DeepLApiClient;
import org.example.web.FtApiClient;
import org.example.web.LibreApiClient;

public class TranslationProviderFactory {
    private TranslationProviderFactory() {
        throw new IllegalStateException("Utility class");
    }

    public static TranslationProvider getTranslationProvider(String providerName, String apiKey) {
        return switch (providerName) {
            case "FT" -> new FtApiClient();
            case "DeepL" -> new DeepLApiClient(apiKey);
            case "LibreTranslate" -> new LibreApiClient();
            case "Cohere" -> new CohereApiClient(apiKey);
            default -> throw new UnknownException("Unknown provider name: " + providerName);
        };
    }
}
