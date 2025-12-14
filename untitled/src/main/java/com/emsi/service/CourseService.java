package com.emsi.service;

import com.emsi.dao.impl.CoursDaoImpl;
import com.emsi.model.entity.Cours;
import java.util.List;

public class CourseService {

    private final CoursDaoImpl coursDao = new CoursDaoImpl();

    public List<Cours> findAllCourses() {
        // La couche Service peut ajouter ici de la logique métier si nécessaire
        // (ex: filtrer les cours inactifs, vérifier les droits, etc.)
        return coursDao.findAll();
    }

    public Cours saveCourse(Cours cours) {
        // Logique métier : validation du niveau, vérification de l'enseignant, etc.
        return coursDao.save(cours);
    }

    // Ajoutez ici les méthodes de filtrage (ex: findByEnseignant(Long enseignantId))
}