package org.example.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.exception.JsonMappingException;
import org.example.exception.UnknownException;
import org.example.util.Localization;

import java.net.http.HttpResponse;

public class ResponseHandler {
    private static final ObjectMapper mapper = new ObjectMapper();

    private ResponseHandler() {
        throw new IllegalStateException("Utility class");
    }

    public static<T> T handleFtApiResponse(HttpResponse<String> response, Class<T> responseClass) {
        try {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            } else {
                throw new UnknownException(Localization.get("error.ft", response.statusCode()));
            }
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException(ex.getMessage());
        }
    }

    public static<T> T handleDeepLApiResponse(HttpResponse<String> response, Class<T> responseClass) {
        try {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            } else {
                throw new UnknownException(Localization.get("error.deepl", response.statusCode()));
            }
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException(ex.getMessage());
        }
    }

    public static<T> T handleLibreTranslateResponse(HttpResponse<String> response, Class<T> responseClass) {
        try {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            } else {
                throw new UnknownException(Localization.get("error.libre", response.statusCode()));
            }
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException(ex.getMessage());
        }
    }

    public static<T> T handleCohereResponse(HttpResponse<String> response, Class<T> responseClass) {
        try {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            } else {
                throw new UnknownException(Localization.get("error.cohere", response.statusCode()));
            }
        } catch (JsonProcessingException ex) {
            throw new JsonMappingException(ex.getMessage());
        }
    }
}
