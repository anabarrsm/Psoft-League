

package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "grupos_bolao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrupoBolao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nome;
    private String descricao;
    
    @ManyToOne
    @JoinColumn(nullable = false)
    private Campeonato campeonato;
    
    @ManyToOne
    private Usuario criador;

    @OneToMany(mappedBy = "grupo")
    @Builder.Default
    private Set<Palpite> palpites = new HashSet<>();
    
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

    @OneToOne(mappedBy = "grupo", cascade = CascadeType.ALL)
    private ConfiguracaoPontuacao configuracaoPontuacao;

    @OneToOne(
        mappedBy = "grupo",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private ConfiguracaoPalpite configuracaoPalpite;

    public ConfiguracaoPontuacao getConfiguracaoPontuacao() {
        return configuracaoPontuacao;
    }

    public void setConfiguracaoPontuacao(ConfiguracaoPontuacao configuracaoPontuacao) {
        this.configuracaoPontuacao = configuracaoPontuacao;
    }
}