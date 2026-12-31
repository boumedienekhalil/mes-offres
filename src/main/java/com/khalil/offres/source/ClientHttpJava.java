package com.khalil.offres.source;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Lecture des sites avec le client HTTP de Java.
 */
@Component
public class ClientHttpJava implements ClientHttp {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * {@inheritDoc}
     */
    @Override
    public String lire(String url) throws IOException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(45))
                .header("Accept", "application/json")
                .header("User-Agent", "mes-offres/1.0 (usage personnel)")
                .build();
        try {
            HttpResponse<String> reponse = client.send(requete,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (reponse.statusCode() != 200) {
                throw new IOException("Réponse " + reponse.statusCode());
            }
            return reponse.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Lecture interrompue", e);
        }
    }
}
