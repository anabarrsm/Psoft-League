package com.ufcg.psoft.project.exception;

public class PalpiteFechadoException extends ProjectException {

    public PalpiteFechadoException() {
        super("O periodo para alteracao ou exclusao do palpite foi encerrado.");
    }
}