package com.khalil.offres.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Dernière lecture d'un site, pour respecter le délai qu'il demande.
 */
@Entity
@Table(name = "synchronisation")
public class Synchronisation {

    /** Nom du site. */
    @Id
    @Column(length = 40)
    private String source;

    /** Date de la dernière lecture. */
    private LocalDateTime derniereTentative;

    /** Vrai si la dernière lecture a réussi. */
    private boolean reussie;

    /**
     * Lit le champ source.
     *
     * @return nom du site
     */
    public String getSource() {
        return source;
    }

    /**
     * Modifie le champ source.
     *
     * @param source nom du site
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * Lit le champ derniereTentative.
     *
     * @return date de la dernière lecture
     */
    public LocalDateTime getDerniereTentative() {
        return derniereTentative;
    }

    /**
     * Modifie le champ derniereTentative.
     *
     * @param derniereTentative date de la dernière lecture
     */
    public void setDerniereTentative(LocalDateTime derniereTentative) {
        this.derniereTentative = derniereTentative;
    }

    /**
     * Lit le champ reussie.
     *
     * @return vrai si la dernière lecture a réussi
     */
    public boolean isReussie() {
        return reussie;
    }

    /**
     * Modifie le champ reussie.
     *
     * @param reussie vrai si la dernière lecture a réussi
     */
    public void setReussie(boolean reussie) {
        this.reussie = reussie;
    }
}
