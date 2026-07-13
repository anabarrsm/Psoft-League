package com.ufcg.psoft.project.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;

@ControllerAdvice
public class ErrorHandlingControllerAdvice {

    private CustomErrorType defaultCustomErrorTypeConstruct(
            String message) {

        return CustomErrorType.builder()
                .timestamp(LocalDateTime.now())
                .errors(new ArrayList<>())
                .message(message)
                .build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {

        CustomErrorType customErrorType =
                defaultCustomErrorTypeConstruct(
                        "Erros de validacao encontrados"
                );

        for (FieldError fieldError :
                exception.getBindingResult().getFieldErrors()) {

            customErrorType.getErrors()
                    .add(fieldError.getDefaultMessage());
        }

        return customErrorType;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onConstraintViolation(
            ConstraintViolationException exception) {

        CustomErrorType customErrorType =
                defaultCustomErrorTypeConstruct(
                        "Erros de validacao encontrados"
                );

        for (ConstraintViolation<?> violation :
                exception.getConstraintViolations()) {

            customErrorType.getErrors()
                    .add(violation.getMessage());
        }

        return customErrorType;
    }

    @ExceptionHandler(
            ConfiguracaoPalpiteNaoEncontradaException.class
    )
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public CustomErrorType onConfiguracaoPalpiteNaoEncontrada(
            ConfiguracaoPalpiteNaoEncontradaException exception) {

        return defaultCustomErrorTypeConstruct(
                exception.getMessage()
        );
    }

    @ExceptionHandler(
            ConfiguracaoPalpiteJaExisteException.class
    )
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public CustomErrorType onConfiguracaoPalpiteJaExiste(
            ConfiguracaoPalpiteJaExisteException exception) {

        return defaultCustomErrorTypeConstruct(
                exception.getMessage()
        );
    }

    @ExceptionHandler(
            ConfiguracaoPalpiteInvalidaException.class
    )
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onConfiguracaoPalpiteInvalida(
            ConfiguracaoPalpiteInvalidaException exception) {

        return defaultCustomErrorTypeConstruct(
                exception.getMessage()
        );
    }

    @ExceptionHandler(UsuarioNaoOrganizadorException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public CustomErrorType onUsuarioNaoOrganizador(
            UsuarioNaoOrganizadorException exception) {

        return defaultCustomErrorTypeConstruct(
                exception.getMessage()
        );
    }

    @ExceptionHandler(ProjectException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onProjectException(
            ProjectException exception) {

        return defaultCustomErrorTypeConstruct(
                exception.getMessage()
        );
    }
}