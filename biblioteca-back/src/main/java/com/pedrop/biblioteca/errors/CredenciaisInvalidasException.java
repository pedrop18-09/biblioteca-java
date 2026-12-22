package com.pedrop.biblioteca.errors;

public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException(String mensagem){
        super(mensagem);
    }
}
