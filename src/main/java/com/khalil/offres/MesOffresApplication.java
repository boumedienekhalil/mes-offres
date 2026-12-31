package com.khalil.offres;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du programme : recherche, notation et suivi des offres d'emploi.
 */
@SpringBootApplication
public class MesOffresApplication {

    /**
     * Démarre le serveur local.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        SpringApplication.run(MesOffresApplication.class, args);
    }
}
