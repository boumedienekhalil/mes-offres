package com.khalil.offres.source;

import java.io.IOException;

/**
 * Lecture d'une adresse web. Remplacée par de faux contenus dans les tests.
 */
public interface ClientHttp {

    /**
     * Lit le contenu d'une adresse.
     *
     * @param url adresse à lire
     * @return texte reçu
     * @throws IOException si le site ne répond pas correctement
     */
    String lire(String url) throws IOException;
}
