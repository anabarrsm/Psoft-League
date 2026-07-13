package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "partidas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Partida {

    @Id
    private Long idApi;

    @Column(nullable = false)
    private String timeMandante;

    @Column(nullable = false)
    private String timeVisitante;

    private Integer golsMandante;

    private Integer golsVisitante;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPartida status;

    private Integer rodada;

    private String fase;

    private LocalDateTime ultimaSincronizacao;

    @ManyToOne
    @JoinColumn(name = "campeonato_id", nullable = false)
    private Campeonato campeonato;

    @OneToMany(mappedBy = "partida")
    @Builder.Default
    private Set<Palpite> palpites = new HashSet<>();

    public boolean atualizarDados(
            String timeMandante,
            String timeVisitante,
            Integer golsMandante,
            Integer golsVisitante,
            LocalDateTime dataHora,
            StatusPartida status,
            Integer rodada,
            String fase) {

        boolean foiAlterada =
                !Objects.equals(this.timeMandante, timeMandante)
                        || !Objects.equals(this.timeVisitante, timeVisitante)
                        || !Objects.equals(this.golsMandante, golsMandante)
                        || !Objects.equals(this.golsVisitante, golsVisitante)
                        || !Objects.equals(this.dataHora, dataHora)
                        || !Objects.equals(this.status, status)
                        || !Objects.equals(this.rodada, rodada)
                        || !Objects.equals(this.fase, fase);

        this.timeMandante = timeMandante;
        this.timeVisitante = timeVisitante;
        this.golsMandante = golsMandante;
        this.golsVisitante = golsVisitante;
        this.dataHora = dataHora;
        this.status = status;
        this.rodada = rodada;
        this.fase = fase;
        this.ultimaSincronizacao = LocalDateTime.now();

        return foiAlterada;
    }
}