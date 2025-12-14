package com.emsi.dao;

import com.emsi.model.entity.Inscription;

import java.util.List;
import java.util.Optional;


public interface InscriptionDao extends GenericDao<Inscription> {

    // Méthode spécifique pour implémenter la règle métier (vérifier l'unicité de l'inscription)
    Optional<Inscription> findByEtudiantAndCours(Long etudiantId, Long coursId);

    // Méthode pour récupérer toutes les inscriptions d'un cours spécifique
    List<Inscription> findInscriptionsByCours(Long coursId);
}