package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String endereco; 

    @Column(nullable = false)
    private String codigo; 

    @Column(nullable = true, unique = true) 
    private String email;

    @Column(nullable = true)
    private String username;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Perfil perfil = Perfil.PADRAO;

    public enum Perfil { PADRAO, ADMIN }
}