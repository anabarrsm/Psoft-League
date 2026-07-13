package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "classificacoes",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "campeonato_id",
                                "time_id"
                        }
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Classificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "campeonato_id", nullable = false)
    private Campeonato campeonato;

    @Column(name = "time_id", nullable = false)
    private Long timeId;

    @Column(nullable = false)
    private String nomeTime;

    private Integer posicao;

    private Integer jogos;

    private Integer vitorias;

    private Integer empates;

    private Integer derrotas;

    private Integer pontos;

    private Integer golsPro;

    private Integer golsContra;

    private Integer saldoGols;

    private LocalDateTime ultimaSincronizacao;

    public void atualizar(
            String nomeTime,
            Integer posicao,
            Integer jogos,
            Integer vitorias,
            Integer empates,
            Integer derrotas,
            Integer pontos,
            Integer golsPro,
            Integer golsContra,
            Integer saldoGols) {

        this.nomeTime = nomeTime;
        this.posicao = posicao;
        this.jogos = jogos;
        this.vitorias = vitorias;
        this.empates = empates;
        this.derrotas = derrotas;
        this.pontos = pontos;
        this.golsPro = golsPro;
        this.golsContra = golsContra;
        this.saldoGols = saldoGols;
        this.ultimaSincronizacao = LocalDateTime.now();
    }
}