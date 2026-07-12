package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "configuracoes_palpite")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfiguracaoPalpite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private Integer minutosAbertura = 120;

    @Column(nullable = false)
    @Builder.Default
    private Integer minutosFechamento = 0;

    @OneToOne
    @JoinColumn(name = "grupo_id", nullable = false, unique = true)
    private GrupoBolao grupo;
}