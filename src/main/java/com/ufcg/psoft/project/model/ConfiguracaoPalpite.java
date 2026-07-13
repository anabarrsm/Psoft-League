package com.ufcg.psoft.project.model;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracoes_palpite")
public class ConfiguracaoPalpite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(
            name = "grupo_id",
            unique = true,
            nullable = false
    )
    private GrupoBolao grupo;

    @Column(nullable = false)
    private Integer minutosAbertura;

    @Column(nullable = false)
    private Integer minutosFechamento;

    public ConfiguracaoPalpite() {
    }

    public ConfiguracaoPalpite(
            GrupoBolao grupo,
            Integer minutosAbertura,
            Integer minutosFechamento) {

        this.grupo = grupo;
        this.minutosAbertura = minutosAbertura;
        this.minutosFechamento = minutosFechamento;
    }

    public Long getId() {
        return id;
    }

    public GrupoBolao getGrupo() {
        return grupo;
    }

    public Integer getMinutosAbertura() {
        return minutosAbertura;
    }

    public Integer getMinutosFechamento() {
        return minutosFechamento;
    }

    public void atualizar(
            Integer minutosAbertura,
            Integer minutosFechamento) {

        this.minutosAbertura = minutosAbertura;
        this.minutosFechamento = minutosFechamento;
    }
}