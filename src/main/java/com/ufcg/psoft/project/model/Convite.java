package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "convites")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Convite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    private GrupoBolao grupoBolao;

    @ManyToOne
    private Usuario organizador;

    @ManyToOne
    private Usuario usuarioConvidado;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatusConvite status = StatusConvite.PENDENTE;

    public enum StatusConvite { PENDENTE, ACEITO, RECUSADO, IGNORADO }
}