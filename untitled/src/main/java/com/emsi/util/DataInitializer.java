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
        // Vérification si les données existent déjà (Important pour MySQL avec 'update')
        if (!enseignantDao.findAll().isEmpty()) {
            System.out.println("\n--- Données déjà présentes dans la base LearnFX. Saut de l'initialisation. ---");
            return;
        }

        System.out.println("\n--- Démarrage de l'initialisation des données de test dans MySQL (LearnFX) ---");

        try {
            // 2. Création des Enseignants
            Enseignant profA = enseignantDao.save(new Enseignant(null, "Dr. Dupont", "dupont@emsi.com"));
            Enseignant profB = enseignantDao.save(new Enseignant(null, "Mme. Lefevre", "lefevre@emsi.com"));

            System.out.println("Enseignants créés : " + profA.getNom() + ", " + profB.getNom());

            // 3. Création des Cours
            Cours cours1 = courseService.saveCourse(new Cours(null, "Architecture Logicielle", "M1", profA));
            Cours cours2 = courseService.saveCourse(new Cours(null, "Développement JavaFX", "L3", profB));
            Cours cours3 = courseService.saveCourse(new Cours(null, "Bases de Données Relationnelles", "L3", profA));

            // 4. Création des Chapitres
            chapitreDao.save(new Chapitre(null, "Introduction au DDD", 1, cours1));
            chapitreDao.save(new Chapitre(null, "Patrons de conception", 2, cours1));
            chapitreDao.save(new Chapitre(null, "Concepts de base JavaFX", 1, cours2));

            System.out.println("Cours et Chapitres créés.");

            // 5. Création des Étudiants
            Etudiant etu1 = etudiantDao.save(new Etudiant(null, "Amine Benali", "amine@mail.com"));
            Etudiant etu2 = etudiantDao.save(new Etudiant(null, "Sara Dubois", "sara@mail.com"));
            Etudiant etu3 = etudiantDao.save(new Etudiant(null, "Youssef Zaki", "youssef@mail.com"));

            System.out.println("Étudiants créés.");

            // 6. Inscriptions et Notes
            // Amine -> Architecture Logicielle (avec note)
            Inscription inscr1_1 = inscriptionService.inscrireEtudiant(etu1.getId(), cours1.getId());
            noteService.saisirNoteEtCalculerProgression(inscr1_1.getId(), 15.5);

            // Sara -> Architecture Logicielle (avec note)
            Inscription inscr2_1 = inscriptionService.inscrireEtudiant(etu2.getId(), cours1.getId());
            noteService.saisirNoteEtCalculerProgression(inscr2_1.getId(), 8.0);

            // Youssef -> JavaFX (sans note pour l'instant)
            inscriptionService.inscrireEtudiant(etu3.getId(), cours2.getId());

            System.out.println("SUCCESS: Jeu de données créé dans MySQL (LearnFX).");

        } catch (DoubleInscriptionException e) {
            System.err.println("!!!!! ERREUR METIER : " + e.getMessage() + " !!!!!");
        } catch (Exception e) {
            System.err.println("!!!!! ERREUR FATALE DANS DATA INITIALIZER !!!!!");
            e.printStackTrace();
            throw new RuntimeException("Échec de l'initialisation des données.", e);
        }
    }
}