package com.khalil.offres.source;

import com.khalil.offres.entity.Offre;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/**
 * Site d'offres qui autorise la lecture par un programme.
 */
public interface SourceOffres {

    /**
     * Donne le nom affiché du site.
     *
     * @return nom du site
     */
    String nom();

    /**
     * Donne le délai minimum entre deux lectures.
     *
     * @return délai à respecter
     */
    Duration delaiMinimum();

    /**
     * Lit les offres du site.
     *
     * @return offres trouvées, pas encore notées
     * @throws IOException si le site ne répond pas correctement
     */
    List<Offre> lire() throws IOException;
}
