package com.example.miaplicacion3.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ArticuloNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ArticuloNotFoundException(Long id) {
        super("No existe el artículo con id " + id);
    }
}
