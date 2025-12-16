package com.emsi.util;

import com.emsi.model.entity.*;
import com.emsi.service.CourseService;
import com.emsi.service.InscriptionService;
import com.emsi.service.NoteService;
import com.emsi.dao.impl.GenericDaoImpl;
import com.emsi.service.exception.DoubleInscriptionException;

public class DataInitializer {

    // Services pour garantir l'application des règles métier
    private final InscriptionService inscriptionService = new InscriptionService();
    private final NoteService noteService = new NoteService();
    private final CourseService courseService = new CourseService();

    // DAO génériques pour les entités simples
    private final GenericDaoImpl<Etudiant> etudiantDao = new GenericDaoImpl<>(Etudiant.class);
    private final GenericDaoImpl<Enseignant> enseignantDao = new GenericDaoImpl<>(Enseignant.class);
    private final GenericDaoImpl<Chapitre> chapitreDao = new GenericDaoImpl<>(Chapitre.class);

    public void initializeData() {
        System.out.println("\n--- Démarrage de l'initialisation des données de test ---");

        try {
            // 1. Création des Enseignants
            Enseignant profA = enseignantDao.save(new Enseignant(null, "Dr. Dupont", "dupont@emsi.com"));
            Enseignant profB = enseignantDao.save(new Enseignant(null, "Mme. Lefevre", "lefevre@emsi.com"));

            // Log de vérification
            System.out.println("Enseignants créés : " + profA.getNom() + ", " + profB.getNom());

            // 2. Création des Cours (Utilise le constructeur avec 4 arguments)
            Cours cours1 = new Cours(null, "Architecture Logicielle", "M1", profA);
            Cours cours2 = new Cours(null, "Développement JavaFX", "L3", profB);
            Cours cours3 = new Cours(null, "Bases de Données Relationnelles", "L3", profA);

            cours1 = courseService.saveCourse(cours1);
            cours2 = courseService.saveCourse(cours2);
            cours3 = courseService.saveCourse(cours3);

            // 3. Création des Chapitres (Doit être lié au Cours qui a son ID)
            Chapitre ch1_1 = new Chapitre(null, "Introduction au DDD", 1, cours1);
            Chapitre ch1_2 = new Chapitre(null, "Patrons de conception", 2, cours1);
            Chapitre ch2_1 = new Chapitre(null, "Concepts de base JavaFX", 1, cours2);

            chapitreDao.save(ch1_1);
            chapitreDao.save(ch1_2);
            chapitreDao.save(ch2_1);

            System.out.println("Chapitres créés pour les cours.");

            // 4. Création des Étudiants
            Etudiant etu1 = etudiantDao.save(new Etudiant(null, "Amine Benali", "amine@mail.com"));
            Etudiant etu2 = etudiantDao.save(new Etudiant(null, "Sara Dubois", "sara@mail.com"));
            Etudiant etu3 = etudiantDao.save(new Etudiant(null, "Youssef Zaki", "youssef@mail.com"));

            System.out.println("Étudiants créés.");

            // 5. Création des Inscriptions et Saisie des Notes (Utilisation du Service)

            // Amine -> Arch. Log.
            Inscription inscr1_1 = inscriptionService.inscrireEtudiant(etu1.getId(), cours1.getId());
            noteService.saisirNoteEtCalculerProgression(inscr1_1.getId(), 15.5);

            // Sara -> Arch. Log.
            Inscription inscr2_1 = inscriptionService.inscrireEtudiant(etu2.getId(), cours1.getId());
            noteService.saisirNoteEtCalculerProgression(inscr2_1.getId(), 8.0);

            // Youssef -> JavaFX
            inscriptionService.inscrireEtudiant(etu3.getId(), cours2.getId());

            System.out.println("SUCCESS: Jeu de données créé et persistant. Prêt à l'affichage.");

        } catch (DoubleInscriptionException e) {
            // Gère l'exception métier spécifique
            System.err.println("!!!!! ERREUR METIER GÉRÉE : " + e.getMessage() + " !!!!!");
            // Le processus peut continuer après cette erreur gérée
        } catch (Exception e) {
            // Gère toutes les autres exceptions (NullPointer, SQL, Hibernate, etc.)
            System.err.println("!!!!! ERREUR FATALE DANS DATA INITIALIZER : Voir ci-dessous pour la cause !!!!!");
            e.printStackTrace(); // Affichage de la stack trace DÉTAILLÉE

            // Relancer l'exception pour que le processus arrête l'application et que le log s'affiche
            throw new RuntimeException("Échec de l'initialisation des données de test.", e);
        }
    }
}