package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;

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

    // Nous ajouterons la liste des Inscriptions plus tard (One-to-Many vers Inscription)
}