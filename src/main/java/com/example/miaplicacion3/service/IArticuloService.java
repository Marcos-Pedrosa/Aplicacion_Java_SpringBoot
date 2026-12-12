package com.example.miaplicacion3.service;

import java.util.List;
import java.util.Optional;

import com.example.miaplicacion3.entity.Articulo;

public interface IArticuloService {

    List<Articulo> findAll();

    Optional<Articulo> findById(Long id);

    /** Borra el artículo; devuelve false si no existía. */
    boolean deleteById(Long id);

    Articulo save(Articulo articulo);
}
