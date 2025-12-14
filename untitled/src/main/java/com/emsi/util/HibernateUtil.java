package com.emsi.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Gère la SessionFactory d'Hibernate, garantissant qu'elle est initialisée une seule fois
 * et correctement fermée à l'arrêt de l'application.
 */
public class HibernateUtil {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            // Charge la configuration à partir du fichier hibernate.cfg.xml
            // et construit la SessionFactory.
            return new Configuration().configure().buildSessionFactory();
        } catch (Throwable ex) {
            // Loggez l'erreur pour le débogage et lancez une erreur d'initialisation
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Retourne l'unique instance de SessionFactory.
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Ferme les caches et les pools de connexion de la SessionFactory.
     */
    public static void shutdown() {
        if (sessionFactory != null) {
            getSessionFactory().close();
        }
        System.out.println("Hibernate SessionFactory fermée.");
    }
}