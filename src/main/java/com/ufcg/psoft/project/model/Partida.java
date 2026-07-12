package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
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

    @ManyToOne
    @JoinColumn(name = "campeonato_id", nullable = false)
    private Campeonato campeonato;

    @OneToMany(mappedBy = "partida")
    @Builder.Default
    private Set<Palpite> palpites = new HashSet<>();
}