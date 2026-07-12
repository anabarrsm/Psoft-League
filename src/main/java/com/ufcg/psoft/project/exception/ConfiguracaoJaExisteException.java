package com.ufcg.psoft.project.exception;

public class ConfiguracaoJaExisteException extends ProjectException {

    public ConfiguracaoJaExisteException() {
        super("Este grupo ja possui configuracao de pontuacao.");
    }
}