package com.ufcg.psoft.project.exception;

public class ConfiguracaoPalpiteJaExisteException extends ProjectException {

    public ConfiguracaoPalpiteJaExisteException() {
        super("O grupo ja possui uma configuracao de palpites.");
    }
}