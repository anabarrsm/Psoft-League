package com.ufcg.psoft.project.exception;

public class PalpiteJaExisteException extends ProjectException {

    public PalpiteJaExisteException() {
        super("O usuario ja possui um palpite para esta partida neste grupo.");
    }

}