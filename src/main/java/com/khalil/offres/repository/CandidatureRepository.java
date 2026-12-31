package com.khalil.offres.repository;

import com.khalil.offres.entity.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux candidatures.
 */
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    /**
     * Liste toutes les candidatures, les plus récentes d'abord.
     *
     * @return candidatures triées
     */
    List<Candidature> findAllByOrderByDateEnvoiDescIdDesc();

    /**
     * Indique si une candidature existe déjà pour une offre.
     *
     * @param offreId identifiant de l'offre
     * @return vrai si elle existe
     */
    boolean existsByOffreId(Long offreId);
}
