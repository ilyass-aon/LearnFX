package com.emsi.dao.impl;

import com.emsi.dao.InscriptionDao;
import com.emsi.model.entity.Inscription;
import com.emsi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Optional;

// Hérite des méthodes CRUD de base
public class InscriptionDaoImpl extends GenericDaoImpl<Inscription> implements InscriptionDao {

    public InscriptionDaoImpl() {
        super(Inscription.class);
    }

    @Override
    public Optional<Inscription> findByEtudiantAndCours(Long etudiantId, Long coursId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Inscription> query = session.createQuery(
                    "FROM Inscription i WHERE i.etudiant.id = :etudiantId AND i.cours.id = :coursId",
                    Inscription.class
            );
            query.setParameter("etudiantId", etudiantId);
            query.setParameter("coursId", coursId);

            // getSingleResultOrNull est utilisé pour s'assurer que nous récupérons au plus un résultat
            return Optional.ofNullable(query.uniqueResultOptional().orElse(null));
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public List<Inscription> findInscriptionsByCours(Long coursId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Inscription> query = session.createQuery(
                    "FROM Inscription i WHERE i.cours.id = :coursId",
                    Inscription.class
            );
            query.setParameter("coursId", coursId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}