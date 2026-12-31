package com.khalil.offres.repository;

import com.khalil.offres.entity.Offre;
import com.khalil.offres.entity.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Accès aux offres enregistrées.
 */
public interface OffreRepository extends JpaRepository<Offre, Long> {

    /**
     * Liste les offres ayant un des statuts, les mieux notées d'abord.
     *
     * @param statuts statuts recherchés
     * @return offres triées par note puis par date
     */
    List<Offre> findByStatutInOrderByScoreDescDatePublicationDesc(Collection<StatutOffre> statuts);
}
