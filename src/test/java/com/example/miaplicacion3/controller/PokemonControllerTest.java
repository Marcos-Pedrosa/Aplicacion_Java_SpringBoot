package com.example.miaplicacion3.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.miaplicacion3.dto.Pokemon;
import com.example.miaplicacion3.exception.PokeApiUnavailableException;
import com.example.miaplicacion3.exception.PokemonNotFoundException;
import com.example.miaplicacion3.service.PokemonService;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokemonService pokemonService;

    @Test
    void infoMuestraLaFichaDelPokemon() throws Exception {
        Pokemon pikachu = new Pokemon();
        pikachu.setId(25);
        pikachu.setName("pikachu");
        when(pokemonService.getPokemon("pikachu")).thenReturn(pikachu);

        mockMvc.perform(get("/pokemon/info/pikachu"))
                .andExpect(status().isOk())
                .andExpect(view().name("pokemon/info"))
                .andExpect(model().attributeExists("pokemon"));
    }

    @Test
    void unPokemonInexistenteMuestraMensajeConEstado404() throws Exception {
        when(pokemonService.getPokemon("missingno")).thenThrow(new PokemonNotFoundException("missingno"));

        mockMvc.perform(get("/pokemon/info/missingno"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("pokemon/info"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void siLaApiFallaMuestraMensajeConEstado502() throws Exception {
        when(pokemonService.getPokemon("pikachu")).thenThrow(new PokeApiUnavailableException("caída", null));

        mockMvc.perform(get("/pokemon/info/pikachu"))
                .andExpect(status().isBadGateway())
                .andExpect(view().name("pokemon/info"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void buscarRedirigeALaFicha() throws Exception {
        mockMvc.perform(get("/pokemon/buscar").param("nombre", " pikachu "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pokemon/info/pikachu"));
    }

    @Test
    void buscarSinNombreVuelveAlInicio() throws Exception {
        mockMvc.perform(get("/pokemon/buscar").param("nombre", "  "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
