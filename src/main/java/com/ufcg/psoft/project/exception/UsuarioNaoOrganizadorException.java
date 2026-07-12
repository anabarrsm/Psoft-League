package com.ufcg.psoft.project.exception;

public class UsuarioNaoOrganizadorException extends ProjectException {

    public UsuarioNaoOrganizadorException() {
        super("Somente o organizador pode configurar a pontuacao.");
    }
}