package com.emsi.service;

import com.emsi.model.entity.Etudiant;
import com.emsi.util.HibernateUtil;
import org.hibernate.Session;

public class EtudiantService {

    public Etudiant getEtudiantWithInscriptions(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT e FROM Etudiant e " +
                                    "LEFT JOIN FETCH e.inscriptions i " +
                                    "LEFT JOIN FETCH i.cours " +
                                    "LEFT JOIN FETCH i.note " +
                                    "WHERE e.id = :id", Etudiant.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}