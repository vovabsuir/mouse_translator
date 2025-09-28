package org.example.web;

import lombok.Getter;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.Executors;

public class HttpClientObject {
    @Getter
    private static final HttpClient instance = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .executor(Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "http-worker");
                t.setDaemon(true);
                return t;
            }))
            .build();

    private HttpClientObject() {
        throw new IllegalStateException("Singleton class");
    }
}
