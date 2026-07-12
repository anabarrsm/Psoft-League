package com.ufcg.psoft.project.model;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracoes_pontuacao")
public class ConfiguracaoPontuacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer pontosVencedor;

    private Integer pontosEmpate;

    private Integer pontosPlacarExato;

    private Integer bonusRodada;

    private Integer bonusMataMata;

    @OneToOne
    @JoinColumn(name = "grupo_id", unique = true)
    private GrupoBolao grupo;

    public ConfiguracaoPontuacao() {
    }

    public ConfiguracaoPontuacao(
            GrupoBolao grupo,
            Integer pontosVencedor,
            Integer pontosEmpate,
            Integer pontosPlacarExato,
            Integer bonusRodada,
            Integer bonusMataMata) {

        this.grupo = grupo;
        this.pontosVencedor = pontosVencedor;
        this.pontosEmpate = pontosEmpate;
        this.pontosPlacarExato = pontosPlacarExato;
        this.bonusRodada = bonusRodada;
        this.bonusMataMata = bonusMataMata;
    }

    public Long getId() {
        return id;
    }

    public GrupoBolao getGrupo() {
        return grupo;
    }

    public Integer getPontosVencedor() {
        return pontosVencedor;
    }

    public Integer getPontosEmpate() {
        return pontosEmpate;
    }

    public Integer getPontosPlacarExato() {
        return pontosPlacarExato;
    }

    public Integer getBonusRodada() {
        return bonusRodada;
    }

    public Integer getBonusMataMata() {
        return bonusMataMata;
    }

    public void atualizar(
            Integer vencedor,
            Integer empate,
            Integer placar,
            Integer rodada,
            Integer mataMata) {

        this.pontosVencedor = vencedor;
        this.pontosEmpate = empate;
        this.pontosPlacarExato = placar;
        this.bonusRodada = rodada;
        this.bonusMataMata = mataMata;
    }
}