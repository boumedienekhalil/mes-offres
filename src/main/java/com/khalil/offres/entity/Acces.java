package com.khalil.offres.entity;

/**
 * Possibilité de prendre le poste depuis le pays de résidence.
 */
public enum Acces {
    /** Poste dans le pays, ou télétravail ouvert au monde entier. */
    OUVERT,
    /** Poste sur place à l'étranger : autorisation de travail nécessaire. */
    AUTORISATION,
    /** Télétravail limité à d'autres pays. */
    LIMITE
}
