package com.ufcg.psoft.project.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "campeonatos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder
public class Campeonato {
    @Id
    private String id; 
    private String nome;
    private String urlApi;
    
    @Builder.Default
    private boolean ativo = false;
}