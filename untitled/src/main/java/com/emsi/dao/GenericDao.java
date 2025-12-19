package com.emsi.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interface DAO générique pour les opérations CRUD de base.
 * @param <T> Le type de l'entité (ex: Cours, Enseignant)
 */
public interface GenericDao<T> {

    T save(T entity);

    Optional<T> findById(Long id);


    List<T> findAll();

    void delete(T entity);

}