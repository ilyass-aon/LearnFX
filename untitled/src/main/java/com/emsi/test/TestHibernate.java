package com.emsi.test;

import com.emsi.model.entity.Enseignant;
import com.emsi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;

public class TestHibernate {

    public static void main(String[] args) {
        // 1. Initialisation : Tente de charger la SessionFactory (et donc le hibernate.cfg.xml)
        System.out.println("--- Démarrage de la SessionFactory Hibernate... ---");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            System.out.println("SUCCESS: SessionFactory créée et session ouverte.");

            // 2. Test de la persistance (INSERT)
            testEnseignantCreation(session);

            // 3. Test de la lecture (SELECT)
            testEnseignantRead(session);

        } catch (Exception e) {
            System.err.println("ERREUR CRITIQUE lors du test Hibernate : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 4. Arrêt propre d'Hibernate
            System.out.println("--- Arrêt d'Hibernate... ---");
            HibernateUtil.shutdown();
        }
    }

    private static void testEnseignantCreation(Session session) {
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            Enseignant prof = new Enseignant();
            prof.setNom("Alice Martin");
            prof.setEmail("alice.martin@emsi.com");

            session.persist(prof);
            transaction.commit();

            System.out.println("SUCCESS: Enseignant créé avec l'ID: " + prof.getId());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("ERREUR lors de la persistance de l'Enseignant.");
            e.printStackTrace();
        }
    }

    private static void testEnseignantRead(Session session) {
        try {
            // Requête HQL pour lire les enseignants
            Query<Enseignant> query = session.createQuery("FROM Enseignant", Enseignant.class);
            List<Enseignant> enseignants = query.list();

            System.out.println("\nSUCCESS: " + enseignants.size() + " enseignant(s) trouvé(s) dans la base.");
            enseignants.forEach(e -> System.out.println(" -> Nom: " + e.getNom() + ", Email: " + e.getEmail()));

        } catch (Exception e) {
            System.err.println("ERREUR lors de la lecture des Enseignants.");
            e.printStackTrace();
        }
    }
}