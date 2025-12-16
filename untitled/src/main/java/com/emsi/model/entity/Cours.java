package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "COUR")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"chapitres", "inscriptions"}) // Pour éviter les boucles infinies
@EqualsAndHashCode(exclude = {"chapitres", "inscriptions"})
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    private String niveau; // Ex: L3, M1, etc.

    // Relation Many-to-One vers Enseignant (Règle : 1 cours a 1 enseignant responsable)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    // Relation One-to-Many vers Chapitre
    // Le 'mappedBy' indique que c'est la propriété 'cours' dans l'entité Chapitre qui gère la clé étrangère.
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Chapitre> chapitres;

    // Relation One-to-Many vers Inscription (via l'entité de jointure)
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL)
    private Set<Inscription> inscriptions;

    public Cours(Long id, String titre, String niveau, Enseignant enseignant) {
        this.id = id;
        this.titre = titre;
        this.niveau = niveau;
        this.enseignant = enseignant;
        this.chapitres = new java.util.HashSet<>();
        this.inscriptions = new java.util.HashSet<>();
    }
}