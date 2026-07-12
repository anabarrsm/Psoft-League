package com.ufcg.psoft.project.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "palpites",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "usuario_id",
                                "grupo_id",
                                "partida_id"
                        }
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Palpite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer golsMandante;

    @Column(nullable = false)
    private Integer golsVisitante;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private LocalDateTime dataAtualizacao;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoBolao grupo;

    @ManyToOne
    @JoinColumn(name = "partida_id", nullable = false)
    private Partida partida;


    @PrePersist
    public void prePersist() {
        this.dataCriacao = LocalDateTime.now();
    }

    public void atualizar(
            Integer golsMandante,
            Integer golsVisitante) {

        this.golsMandante = golsMandante;
        this.golsVisitante = golsVisitante;
        this.dataAtualizacao = LocalDateTime.now();
    }

}