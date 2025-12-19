package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ETUDIANT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private Set<Inscription> inscriptions;

    public Etudiant(Long id, String nom, String email) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.inscriptions = new HashSet<>(); // Initialisation par défaut
    }
}