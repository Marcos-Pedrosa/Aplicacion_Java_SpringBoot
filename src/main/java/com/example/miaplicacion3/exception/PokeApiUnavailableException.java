package com.example.miaplicacion3.exception;

public class PokeApiUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PokeApiUnavailableException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
