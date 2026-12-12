package com.example.miaplicacion3.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.exception.ArticuloNotFoundException;
import com.example.miaplicacion3.service.IArticuloService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ArticuloRestController {

    private final IArticuloService articuloService;

    public ArticuloRestController(IArticuloService articuloService) {
        this.articuloService = articuloService;
    }

    @GetMapping("/lista")
    public List<Articulo> listaArticulos() {
        return articuloService.findAll();
    }

    @GetMapping("/articulo/{id}")
    public Articulo unArticulo(@PathVariable Long id) {
        return articuloService.findById(id).orElseThrow(() -> new ArticuloNotFoundException(id));
    }

    @PostMapping("/articulo")
    @ResponseStatus(HttpStatus.CREATED)
    public Articulo createArticulo(@Valid @RequestBody Articulo articulo) {
        articulo.setId(null); // el id lo genera la base de datos; así no se puede sobrescribir uno existente
        return articuloService.save(articulo);
    }

    @PutMapping("/articulo/{id}")
    public Articulo actualizarArticulo(@PathVariable Long id, @Valid @RequestBody Articulo articulo) {
        if (articuloService.findById(id).isEmpty()) {
            throw new ArticuloNotFoundException(id);
        }
        articulo.setId(id);
        return articuloService.save(articulo);
    }

    @DeleteMapping("/articulo/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArticulo(@PathVariable Long id) {
        if (!articuloService.deleteById(id)) {
            throw new ArticuloNotFoundException(id);
        }
    }
}
