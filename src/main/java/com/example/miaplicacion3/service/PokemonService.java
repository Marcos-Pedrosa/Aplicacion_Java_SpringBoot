package com.example.miaplicacion3.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.example.miaplicacion3.dto.Pokemon;
import com.example.miaplicacion3.exception.PokeApiUnavailableException;
import com.example.miaplicacion3.exception.PokemonNotFoundException;

@Service
public class PokemonService {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PokemonService(RestTemplate restTemplate, @Value("${pokeapi.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    /**
     * Consulta un Pokémon por nombre (no distingue mayúsculas).
     *
     * @throws PokemonNotFoundException si la PokéAPI no lo conoce
     * @throws PokeApiUnavailableException si la PokéAPI no responde o falla
     */
    public Pokemon getPokemon(String nombre) {
        String normalizado = nombre.trim().toLowerCase(Locale.ROOT);
        try {
            // {nombre} se codifica correctamente: no se puede colar nada en la ruta
            Pokemon pokemon = restTemplate.getForObject(baseUrl + "/pokemon/{nombre}", Pokemon.class, normalizado);
            if (pokemon == null) {
                throw new PokeApiUnavailableException("La PokéAPI devolvió una respuesta vacía", null);
            }
            return pokemon;
        } catch (HttpClientErrorException.NotFound e) {
            throw new PokemonNotFoundException(nombre.trim());
        } catch (RestClientException e) {
            throw new PokeApiUnavailableException("No se pudo consultar la PokéAPI", e);
        }
    }
}
