package com.ufcg.psoft.project.exception;

public class PartidaInvalidaException extends ProjectException {

    public PartidaInvalidaException() {
        super("A partida nao pertence ao campeonato do grupo.");
    }

}