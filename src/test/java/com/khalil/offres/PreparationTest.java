package com.khalil.offres;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Vérifie le profil, les lettres, l'échange avec l'extension et la protection des données.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:preparation", "logging.file.name="})
class PreparationTest {

    @TempDir
    static Path dossier;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate web;

    /**
     * Utilise un dossier de données temporaire.
     *
     * @param registre propriétés du test
     */
    @DynamicPropertySource
    static void dossier(DynamicPropertyRegistry registre) {
        registre.add("offres.dossier-donnees", () -> dossier.toString());
    }

    /**
     * Demande une lettre.
     *
     * @param poste intitulé
     * @param lieu  lieu
     * @param texte annonce
     * @return réponse
     */
    private JsonNode lettre(String poste, String lieu, String texte) {
        return web.postForObject("/api/lettre", Map.of("poste", poste, "entreprise", "ACME", "lieu", lieu,
                "texte", texte), JsonNode.class);
    }

    /** La lettre suit la langue de l'annonce et ne cite que les compétences demandées et connues. */
    @Test
    void lettres() {
        JsonNode en = lettre("Java Developer", "Dubai", "We are looking for you: Spring Boot, REST and Kubernetes.");
        assertThat(en.get("langue").asText()).isEqualTo("en");
        assertThat(en.get("texte").asText())
                .contains("Your Java Developer position at ACME", "Java, Spring Boot and REST APIs", "relocation")
                .doesNotContain("Kubernetes", "{", "---");

        JsonNode fr = lettre("Développeur Java", "Alger", "Nous cherchons un profil pour notre équipe avec Angular.");
        assertThat(fr.get("langue").asText()).isEqualTo("fr");
        assertThat(fr.get("texte").asText()).contains("« Développeur Java » chez ACME", "Java et Angular",
                "Je réside dans le pays").doesNotContain("télétravail");

        assertThat(lettre("Développeur PHP", "Paris", "").get("texte").asText())
                .contains("Je vous propose ma candidature");
    }

    /** Le profil et la candidature préparée arrivent à l'extension. */
    @Test
    void preparation() throws Exception {
        Map<String, String> profil = new HashMap<>(Map.of("prenom", "Test", "nom", "Exemple", "email", "t@exemple.com"));
        profil.put("linkedin", "javascript:alert(1)");
        assertThat(web.exchange("/api/mon-profil", HttpMethod.PUT, new HttpEntity<>(profil), String.class)
                .getStatusCode().value()).isEqualTo(400);
        profil.put("linkedin", "https://www.linkedin.com/in/test");
        web.put("/api/mon-profil", profil);
        assertThat(web.getForObject("/api/mon-profil", JsonNode.class).get("nom").asText()).isEqualTo("Exemple");

        assertThat(web.getForEntity("/api/cv/en", String.class).getStatusCode().value()).isEqualTo(404);
        web.put("/api/preparation", Map.of("poste", "Dev", "url", "https://a.b/c", "langue", "en", "lettre", "Hello"));
        JsonNode p = web.getForObject("/api/preparation", JsonNode.class);
        assertThat(p.get("cv").asBoolean()).isFalse();
        assertThat(p.get("profil").get("email").asText()).isEqualTo("t@exemple.com");

        Files.write(dossier.resolve("cv-en.pdf"), new byte[]{'%', 'P', 'D', 'F'});
        assertThat(web.getForObject("/api/preparation", JsonNode.class).get("cv").asBoolean()).isTrue();
        assertThat(web.getForObject("/api/cv/en", byte[].class)).hasSize(4);
    }

    /** Un site web extérieur ne peut pas lire ni modifier les données. */
    @Test
    void protection() throws Exception {
        assertThat(statut("Host: 127.0.0.1:" + port)).contains("200");
        assertThat(statut("Host: 127.0.0.1:" + port + "\r\nOrigin: chrome-extension://abc")).contains("200");
        assertThat(statut("Host: 127.0.0.1:" + port + "\r\nOrigin: http://127.0.0.1:" + port)).contains("200");
        assertThat(statut("Host: 127.0.0.1:" + port + "\r\nOrigin: https://site-piege.com")).contains("403");
        assertThat(statut("Host: 127.0.0.1:" + port + "\r\nOrigin: null")).contains("403");
        assertThat(statut("Host: site-piege.com:" + port)).contains("403");
    }

    /**
     * Envoie une demande avec des en-têtes choisis.
     *
     * @param entetes en-têtes HTTP
     * @return première ligne de la réponse
     * @throws Exception en cas d'erreur réseau
     */
    private String statut(String entetes) throws Exception {
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.getOutputStream().write(("GET /api/mon-profil HTTP/1.1\r\n" + entetes
                    + "\r\nConnection: close\r\n\r\n").getBytes());
            return new String(s.getInputStream().readAllBytes()).split("\r\n")[0];
        }
    }
}
