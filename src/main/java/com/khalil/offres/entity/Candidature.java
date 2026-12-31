package com.khalil.offres.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Candidature envoyée et son avancement.
 */
@Entity
@Table(name = "candidature")
public class Candidature {

    /** Identifiant. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom de l'entreprise. */
    @Column(nullable = false, length = 200)
    private String entreprise;

    /** Intitulé du poste. */
    @Column(nullable = false, length = 300)
    private String poste;

    /** Ville du poste. */
    @Column(length = 200)
    private String ville;

    /** Site utilisé pour postuler. */
    @Column(length = 100)
    private String site;

    /** Lien vers l'annonce. */
    @Column(length = 1000)
    private String url;

    /** Date d'envoi. */
    @Column(nullable = false)
    private LocalDate dateEnvoi;

    /** Avancement. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatCandidature etat;

    /** Remarque libre. */
    @Column(length = 2000)
    private String note;

    /** Identifiant de l'offre d'origine, si elle vient de la liste. */
    private Long offreId;

    /**
     * Lit le champ id.
     *
     * @return identifiant
     */
    public Long getId() {
        return id;
    }

    /**
     * Modifie le champ id.
     *
     * @param id identifiant
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Lit le champ entreprise.
     *
     * @return nom de l'entreprise
     */
    public String getEntreprise() {
        return entreprise;
    }

    /**
     * Modifie le champ entreprise.
     *
     * @param entreprise nom de l'entreprise
     */
    public void setEntreprise(String entreprise) {
        this.entreprise = entreprise;
    }

    /**
     * Lit le champ poste.
     *
     * @return intitulé du poste
     */
    public String getPoste() {
        return poste;
    }

    /**
     * Modifie le champ poste.
     *
     * @param poste intitulé du poste
     */
    public void setPoste(String poste) {
        this.poste = poste;
    }

    /**
     * Lit le champ ville.
     *
     * @return ville du poste
     */
    public String getVille() {
        return ville;
    }

    /**
     * Modifie le champ ville.
     *
     * @param ville ville du poste
     */
    public void setVille(String ville) {
        this.ville = ville;
    }

    /**
     * Lit le champ site.
     *
     * @return site utilisé pour postuler
     */
    public String getSite() {
        return site;
    }

    /**
     * Modifie le champ site.
     *
     * @param site site utilisé pour postuler
     */
    public void setSite(String site) {
        this.site = site;
    }

    /**
     * Lit le champ url.
     *
     * @return lien vers l'annonce
     */
    public String getUrl() {
        return url;
    }

    /**
     * Modifie le champ url.
     *
     * @param url lien vers l'annonce
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Lit le champ dateEnvoi.
     *
     * @return date d'envoi
     */
    public LocalDate getDateEnvoi() {
        return dateEnvoi;
    }

    /**
     * Modifie le champ dateEnvoi.
     *
     * @param dateEnvoi date d'envoi
     */
    public void setDateEnvoi(LocalDate dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    /**
     * Lit le champ etat.
     *
     * @return avancement
     */
    public EtatCandidature getEtat() {
        return etat;
    }

    /**
     * Modifie le champ etat.
     *
     * @param etat avancement
     */
    public void setEtat(EtatCandidature etat) {
        this.etat = etat;
    }

    /**
     * Lit le champ note.
     *
     * @return remarque libre
     */
    public String getNote() {
        return note;
    }

    /**
     * Modifie le champ note.
     *
     * @param note remarque libre
     */
    public void setNote(String note) {
        this.note = note;
    }

    /**
     * Lit le champ offreId.
     *
     * @return identifiant de l'offre d'origine, si elle vient de la liste
     */
    public Long getOffreId() {
        return offreId;
    }

    /**
     * Modifie le champ offreId.
     *
     * @param offreId identifiant de l'offre d'origine, si elle vient de la liste
     */
    public void setOffreId(Long offreId) {
        this.offreId = offreId;
    }
}
