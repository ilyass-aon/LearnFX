package com.emsi.service;

import com.emsi.dao.impl.CoursDaoImpl;
import com.emsi.model.entity.Cours;
import com.emsi.util.HibernateUtil;

import java.util.List;

public class CourseService {

    private final CoursDaoImpl coursDao = new CoursDaoImpl();

    public List<Cours> findAllCourses() {
        // La couche Service peut ajouter ici de la logique métier si nécessaire
        return coursDao.findAll();
    }

    public Cours saveCourse(Cours cours) {
        // Logique métier : validation du niveau, vérification de l'enseignant, etc.
        return coursDao.save(cours);
    }

    public Cours findCourseDetailsById(Long id) {
        try (org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Fetch Joins pour charger les chapitres, les inscriptions, et l'étudiant associé,
            Cours cours = session.createQuery(
                            "SELECT c FROM Cours c " +
                                    "LEFT JOIN FETCH c.chapitres ch " +
                                    "LEFT JOIN FETCH c.inscriptions i " +
                                    "LEFT JOIN FETCH i.etudiant " + // Chargement EAGER de l'étudiant via Inscription
                                    "LEFT JOIN FETCH i.note " +     // Chargement EAGER de la note via Inscription
                                    "WHERE c.id = :id", Cours.class)
                    .setParameter("id", id)
                    .uniqueResult();

                 return cours;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void deleteCourse(Long id) {
        coursDao.findById(id).ifPresent(cours -> coursDao.delete(cours));
    }


}