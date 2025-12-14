package com.emsi.service;

import com.emsi.dao.impl.CoursDaoImpl;
import com.emsi.dao.impl.EtudiantDaoImpl;
import com.emsi.dao.impl.InscriptionDaoImpl;
import com.emsi.model.entity.Cours;
import com.emsi.model.entity.Etudiant;
import com.emsi.model.entity.Inscription;
import com.emsi.model.entity.Note;
import com.emsi.service.exception.DoubleInscriptionException;

import java.util.Optional;

public class InscriptionService {

    // Injection des dépendances (DAO)
    private final InscriptionDaoImpl inscriptionDao = new InscriptionDaoImpl();
    private final EtudiantDaoImpl etudiantDao = new EtudiantDaoImpl();
    private final CoursDaoImpl coursDao = new CoursDaoImpl();

    /**
     * Inscrit un étudiant à un cours après vérification des règles.
     * @param etudiantId ID de l'étudiant
     * @param coursId ID du cours
     * @return L'inscription créée.
     * @throws DoubleInscriptionException si l'étudiant est déjà inscrit.
     */
    public Inscription inscrireEtudiant(Long etudiantId, Long coursId) throws DoubleInscriptionException {

        Optional<Etudiant> etudiantOpt = etudiantDao.findById(etudiantId);
        Optional<Cours> coursOpt = coursDao.findById(coursId);

        if (etudiantOpt.isEmpty() || coursOpt.isEmpty()) {
            throw new IllegalArgumentException("Étudiant ou Cours non trouvé.");
        }

        Etudiant etudiant = etudiantOpt.get();
        Cours cours = coursOpt.get();

        // Verifier la double inscription
        Optional<Inscription> existingInscription = inscriptionDao.findByEtudiantAndCours(etudiantId, coursId);

        if (existingInscription.isPresent()) {
            throw new DoubleInscriptionException(
                    "L'étudiant " + etudiant.getNom() + " est déjà inscrit au cours " + cours.getTitre()
            );
        }

        // cree une nouvelle inscription
        Inscription nouvelleInscription = new Inscription();
        nouvelleInscription.setEtudiant(etudiant);
        nouvelleInscription.setCours(cours);
        nouvelleInscription.setProgression(0.0); // Progression initiale à zéro

        // Note associée (obligatoire dans notre modèle One-to-One)
        Note noteInitiale = new Note();
        noteInitiale.setValeur(0.0); // Note initiale à zéro
        noteInitiale.setInscription(nouvelleInscription);

        nouvelleInscription.setNote(noteInitiale);

        // 5. Sauvegarde de l inscription
        return inscriptionDao.save(nouvelleInscription);
    }

    // Ajoutez d'autres méthodes de service ici (lister les inscriptions, etc.)
}