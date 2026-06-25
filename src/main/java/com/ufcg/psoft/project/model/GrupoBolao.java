package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "grupos_bolao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrupoBolao {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String nome;
    private String descricao;
    
    @ManyToOne
    @JoinColumn(nullable = false)
    private Campeonato campeonato;
    
    @ManyToOne
    private Usuario criador;
    
    @Enumerated(EnumType.STRING)
    private Privacidade privacidade;
    
    private int limiteParticipantes;

    @ManyToMany
    @Builder.Default
    private Set<Usuario> participantes = new HashSet<>();

    public enum Privacidade { PUBLICO, PRIVADO }

    public void adicionarParticipante(Usuario usuario) {
        if (this.participantes.size() >= limiteParticipantes) {
            throw new RuntimeException("Limite maximo atingido.");
        }
        this.participantes.add(usuario);
    }
}