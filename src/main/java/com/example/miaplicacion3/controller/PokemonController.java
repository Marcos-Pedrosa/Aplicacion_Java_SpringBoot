package com.example.miaplicacion3.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.util.UriUtils;

import com.example.miaplicacion3.exception.PokeApiUnavailableException;
import com.example.miaplicacion3.exception.PokemonNotFoundException;
import com.example.miaplicacion3.service.PokemonService;

@Controller
@RequestMapping("/pokemon")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping("/info/{nombre}")
    public String getInfo(Model model, @PathVariable String nombre) {
        model.addAttribute("pokemon", pokemonService.getPokemon(nombre));
        return "pokemon/info";
    }

    /** Recibe el formulario de la página de inicio y redirige a la ficha. */
    @GetMapping("/buscar")
    public String buscar(@RequestParam String nombre) {
        if (nombre.isBlank()) {
            return "redirect:/";
        }
        return "redirect:/pokemon/info/" + UriUtils.encodePathSegment(nombre.trim(), StandardCharsets.UTF_8);
    }

    @ExceptionHandler(PokemonNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(PokemonNotFoundException ex, Model model) {
        model.addAttribute("error", "No existe ningún Pokémon llamado «" + ex.getNombre() + "».");
        return "pokemon/info";
    }

    @ExceptionHandler(PokeApiUnavailableException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public String apiNoDisponible(Model model) {
        model.addAttribute("error", "No se pudo consultar la PokéAPI. Inténtalo de nuevo en unos minutos.");
        return "pokemon/info";
    }
}
