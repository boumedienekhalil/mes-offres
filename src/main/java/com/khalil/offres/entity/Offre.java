package com.khalil.offres.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Offre d'emploi récupérée sur un site.
 */
@Entity
@Table(name = "offre")
public class Offre {

    /** Identifiant. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom du site d'origine. */
    @Column(nullable = false, length = 40)
    private String source;

    /** Référence unique chez le site d'origine. */
    @Column(nullable = false, length = 500)
    private String reference;

    /** Intitulé du poste. */
    @Column(nullable = false, length = 300)
    private String titre;

    /** Nom de l'entreprise. */
    @Column(length = 200)
    private String entreprise;

    /** Ville, pays ou zone acceptée. */
    @Column(length = 200)
    private String lieu;

    /** Vrai si le poste est en télétravail. */
    private boolean teletravail;

    /** Possibilité de postuler depuis le pays de résidence. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Acces acces;

    /** Lien vers l'annonce. */
    @Column(nullable = false, length = 1000)
    private String url;

    /** Salaire annoncé. */
    @Column(length = 120)
    private String salaire;

    /** Texte de l'annonce, sans balises HTML. */
    @Column(length = 20000)
    private String description;

    /** Date de publication. */
    private LocalDate datePublication;

    /** Date de fin de l'annonce. */
    private LocalDate dateExpiration;

    /** Date d'ajout dans le programme. */
    private LocalDateTime dateImport;

    /** Note sur 100 par rapport au profil. */
    private int score;

    /** Compétences du profil demandées, séparées par des points-virgules. */
    @Column(length = 1000)
    private String pointsForts;

    /** Points à vérifier avant de postuler, séparés par des points-virgules. */
    @Column(length = 1000)
    private String aVerifier;

    /** Situation dans la liste. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutOffre statut;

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
     * Lit le champ source.
     *
     * @return nom du site d'origine
     */
    public String getSource() {
        return source;
    }

    /**
     * Modifie le champ source.
     *
     * @param source nom du site d'origine
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * Lit le champ reference.
     *
     * @return référence unique chez le site d'origine
     */
    public String getReference() {
        return reference;
    }

    /**
     * Modifie le champ reference.
     *
     * @param reference référence unique chez le site d'origine
     */
    public void setReference(String reference) {
        this.reference = reference;
    }

    /**
     * Lit le champ titre.
     *
     * @return intitulé du poste
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Modifie le champ titre.
     *
     * @param titre intitulé du poste
     */
    public void setTitre(String titre) {
        this.titre = titre;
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
     * Lit le champ lieu.
     *
     * @return ville, pays ou zone acceptée
     */
    public String getLieu() {
        return lieu;
    }

    /**
     * Modifie le champ lieu.
     *
     * @param lieu ville, pays ou zone acceptée
     */
    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    /**
     * Lit le champ teletravail.
     *
     * @return vrai si le poste est en télétravail
     */
    public boolean isTeletravail() {
        return teletravail;
    }

    /**
     * Modifie le champ teletravail.
     *
     * @param teletravail vrai si le poste est en télétravail
     */
    public void setTeletravail(boolean teletravail) {
        this.teletravail = teletravail;
    }

    /**
     * Lit le champ acces.
     *
     * @return possibilité de postuler depuis le pays de résidence
     */
    public Acces getAcces() {
        return acces;
    }

    /**
     * Modifie le champ acces.
     *
     * @param acces possibilité de postuler depuis le pays de résidence
     */
    public void setAcces(Acces acces) {
        this.acces = acces;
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
     * Lit le champ salaire.
     *
     * @return salaire annoncé
     */
    public String getSalaire() {
        return salaire;
    }

    /**
     * Modifie le champ salaire.
     *
     * @param salaire salaire annoncé
     */
    public void setSalaire(String salaire) {
        this.salaire = salaire;
    }

    /**
     * Lit le champ description.
     *
     * @return texte de l'annonce, sans balises HTML
     */
    public String getDescription() {
        return description;
    }

    /**
     * Modifie le champ description.
     *
     * @param description texte de l'annonce, sans balises HTML
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Lit le champ datePublication.
     *
     * @return date de publication
     */
    public LocalDate getDatePublication() {
        return datePublication;
    }

    /**
     * Modifie le champ datePublication.
     *
     * @param datePublication date de publication
     */
    public void setDatePublication(LocalDate datePublication) {
        this.datePublication = datePublication;
    }

    /**
     * Lit le champ dateExpiration.
     *
     * @return date de fin de l'annonce
     */
    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    /**
     * Modifie le champ dateExpiration.
     *
     * @param dateExpiration date de fin de l'annonce
     */
    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    /**
     * Lit le champ dateImport.
     *
     * @return date d'ajout dans le programme
     */
    public LocalDateTime getDateImport() {
        return dateImport;
    }

    /**
     * Modifie le champ dateImport.
     *
     * @param dateImport date d'ajout dans le programme
     */
    public void setDateImport(LocalDateTime dateImport) {
        this.dateImport = dateImport;
    }

    /**
     * Lit le champ score.
     *
     * @return note sur 100 par rapport au profil
     */
    public int getScore() {
        return score;
    }

    /**
     * Modifie le champ score.
     *
     * @param score note sur 100 par rapport au profil
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Lit le champ pointsForts.
     *
     * @return compétences du profil demandées, séparées par des points-virgules
     */
    public String getPointsForts() {
        return pointsForts;
    }

    /**
     * Modifie le champ pointsForts.
     *
     * @param pointsForts compétences du profil demandées, séparées par des points-virgules
     */
    public void setPointsForts(String pointsForts) {
        this.pointsForts = pointsForts;
    }

    /**
     * Lit le champ aVerifier.
     *
     * @return points à vérifier avant de postuler, séparés par des points-virgules
     */
    public String getAVerifier() {
        return aVerifier;
    }

    /**
     * Modifie le champ aVerifier.
     *
     * @param aVerifier points à vérifier avant de postuler, séparés par des points-virgules
     */
    public void setAVerifier(String aVerifier) {
        this.aVerifier = aVerifier;
    }

    /**
     * Lit le champ statut.
     *
     * @return situation dans la liste
     */
    public StatutOffre getStatut() {
        return statut;
    }

    /**
     * Modifie le champ statut.
     *
     * @param statut situation dans la liste
     */
    public void setStatut(StatutOffre statut) {
        this.statut = statut;
    }
}
