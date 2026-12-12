package com.example.miaplicacion3.exception;

public class PokemonNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String nombre;

    public PokemonNotFoundException(String nombre) {
        super("No existe ningún Pokémon llamado " + nombre);
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
