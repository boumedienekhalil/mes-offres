package com.khalil.offres;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khalil.offres.entity.Acces;
import com.khalil.offres.entity.Offre;
import com.khalil.offres.service.NotationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Vérifie la notation des offres.
 */
class NotationServiceTest {

    private NotationService notation;

    /**
     * Charge le profil fourni en exemple.
     *
     * @throws Exception si le profil est illisible
     */
    @BeforeEach
    void preparer() throws Exception {
        notation = new NotationService(new ObjectMapper(), "dossier-inexistant");
    }

    /**
     * Crée et note une offre.
     *
     * @param titre       intitulé
     * @param lieu        lieu
     * @param teletravail télétravail ou non
     * @param texte       description
     * @return offre notée
     */
    private Offre noter(String titre, String lieu, boolean teletravail, String texte) {
        Offre o = new Offre();
        o.setTitre(titre);
        o.setLieu(lieu);
        o.setTeletravail(teletravail);
        o.setDescription(texte);
        notation.noter(o);
        return o;
    }

    /** Une offre Java, Spring et Angular ouverte au monde entier obtient une très bonne note. */
    @Test
    void offreIdeale() {
        Offre o = noter("Java Full Stack Developer", "Worldwide", true,
                "Spring Boot, Angular, REST APIs, Hibernate, SQL. 3+ years of experience. AWS is a plus.");
        assertThat(o.getScore()).isGreaterThanOrEqualTo(85);
        assertThat(o.getAcces()).isEqualTo(Acces.OUVERT);
        assertThat(o.getPointsForts()).contains("Java", "Spring Boot", "Angular");
        assertThat(o.getAVerifier()).contains("AWS").doesNotContain("expérience");
    }

    /** JavaScript n'est pas confondu avec Java. */
    @Test
    void javascriptNEstPasJava() {
        Offre o = noter("Frontend Developer", "Worldwide", true, "JavaScript, Java Script and React");
        assertThat(notation.concerneLeProfil(o)).isFalse();
        assertThat(o.getPointsForts()).doesNotContain("Java");
    }

    /** L'accès dépend du lieu. */
    @Test
    void acces() {
        assertThat(noter("Java Developer", "USA", true, "").getAcces()).isEqualTo(Acces.LIMITE);
        assertThat(noter("Java Developer", "Remote - USA", true, "").getAcces()).isEqualTo(Acces.LIMITE);
        assertThat(noter("Java Developer", "Lyon", false, "").getAcces()).isEqualTo(Acces.AUTORISATION);
        assertThat(noter("Java Developer", "Algeria et 70 autres pays", true, "").getAcces()).isEqualTo(Acces.OUVERT);
        assertThat(noter("Java Developer", "Alger", false, "").getAcces()).isEqualTo(Acces.OUVERT);
        assertThat(noter("Java Developer", null, true, "").getAcces()).isEqualTo(Acces.OUVERT);
    }

    /** Une annonce qui exige l'allemand ou trop d'expérience perd des points. */
    @Test
    void exigences() {
        int base = noter("Java Developer", "Berlin", false, "Spring Boot").getScore();
        Offre allemand = noter("Java Developer", "Berlin", false, "Spring Boot. Fluent in German (C1).");
        assertThat(allemand.getScore()).isLessThan(base);
        assertThat(allemand.getAVerifier()).contains("Allemand");
        Offre senior = noter("Java Developer", "Berlin", false, "Spring Boot, 10+ years of professional experience");
        assertThat(senior.getScore()).isLessThan(base);
        assertThat(senior.getAVerifier()).contains("10 ans");
        assertThat(noter("Java Developer", "Berlin", false, "Spring Boot. Our team speaks English in Germany.")
                .getScore()).isEqualTo(base);
    }

    /** Les stages et les autres métiers passent derrière. */
    @Test
    void autresMetiers() {
        int dev = noter("Backend Engineer", "Paris", false, "Java Spring").getScore();
        assertThat(noter("Java Internship", "Paris", false, "Java Spring").getScore()).isLessThan(dev);
        assertThat(noter("Senior Scrum Master", "Paris", false, "Java Spring").getScore()).isLessThan(dev);
        assertThat(noter("Senior .NET Engineer", "Paris", false, "Java Spring").getScore()).isLessThan(dev);
    }

    /** Le temps partiel et les horaires américains font baisser la note. */
    @Test
    void horaires() {
        int base = noter("Java Developer", "Worldwide", true, "Spring Boot").getScore();
        Offre o = noter("Java Developer", "Worldwide", true,
                "Spring Boot\nHours/Week: 20 hrs to start with\nShift Time Zone: EST morning preferred");
        assertThat(o.getScore()).isEqualTo(base - 30);
        assertThat(o.getAVerifier()).contains("Temps partiel", "Horaires américains");
        assertThat(noter("Java Developer", "Worldwide", true, "Spring Boot. Le poste est en CDI, 40 hours per week.")
                .getScore()).isEqualTo(base);
    }

    /** Une technologie obligatoire et absente du CV coûte des points, une technologie en plus n'en coûte pas. */
    @Test
    void obligatoires() {
        assertThat(notation.obligatoiresAbsentes("""
                Minimum Qualifications
                - 1+ years of experience with React.js or React Native.
                - Experience with AWS.
                - SQL databases like MySQL, PostgreSQL, or Oracle.
                Preferred Qualifications
                - Kubernetes
                - Kafka""")).containsExactlyInAnyOrder("React", "AWS");
        assertThat(notation.obligatoiresAbsentes("JSP, Servlets ( MUST ):")).containsExactly("JSP / Servlets");
        assertThat(notation.obligatoiresAbsentes("Our stack: Kafka and AWS")).isEmpty();
        assertThat(notation.obligatoiresAbsentes("Requirements\n- Python is a plus")).isEmpty();
    }
}
