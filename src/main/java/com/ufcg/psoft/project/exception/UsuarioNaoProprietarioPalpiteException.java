package com.ufcg.psoft.project.exception;

public class UsuarioNaoProprietarioPalpiteException extends ProjectException {

    public UsuarioNaoProprietarioPalpiteException() {
        super("Apenas o proprietario do palpite pode altera-lo ou exclui-lo.");
    }
}