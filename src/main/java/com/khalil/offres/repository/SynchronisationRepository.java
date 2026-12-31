package com.khalil.offres.repository;

import com.khalil.offres.entity.Synchronisation;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux dates de lecture des sites.
 */
public interface SynchronisationRepository extends JpaRepository<Synchronisation, String> {
}
