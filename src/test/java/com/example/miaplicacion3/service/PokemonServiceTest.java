package com.example.miaplicacion3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.example.miaplicacion3.dto.Pokemon;
import com.example.miaplicacion3.exception.PokeApiUnavailableException;
import com.example.miaplicacion3.exception.PokemonNotFoundException;

class PokemonServiceTest {

    private static final String BASE_URL = "https://pokeapi.test/api/v2";

    private static final String PIKACHU_JSON = """
            {"id":25,"name":"pikachu","height":4,"weight":60,
             "sprites":{"front_default":"https://img.test/25.png","other":{}},
             "types":[{"slot":1,"type":{"name":"electric","url":"https://x"}}],
             "campo_desconocido":"se ignora"}
            """;

    private MockRestServiceServer server;
    private PokemonService service;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.createServer(restTemplate);
        service = new PokemonService(restTemplate, BASE_URL);
    }

    @Test
    void devuelveElPokemonYNormalizaElNombre() {
        server.expect(requestTo(BASE_URL + "/pokemon/pikachu"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(PIKACHU_JSON, MediaType.APPLICATION_JSON));

        Pokemon pokemon = service.getPokemon("  Pikachu ");

        assertEquals(25, pokemon.getId());
        assertEquals("pikachu", pokemon.getName());
        assertEquals("electric", pokemon.getTiposTexto());
        assertEquals("https://img.test/25.png", pokemon.getImagen());
        assertEquals(0.4, pokemon.getAlturaMetros(), 0.0001);
        assertEquals(6.0, pokemon.getPesoKg(), 0.0001);
        server.verify();
    }

    @Test
    void lanzaPokemonNotFoundSiLaApiDevuelve404() {
        server.expect(requestTo(BASE_URL + "/pokemon/missingno"))
                .andRespond(withResourceNotFound());

        assertThrows(PokemonNotFoundException.class, () -> service.getPokemon("missingno"));
    }

    @Test
    void lanzaPokeApiUnavailableSiLaApiFalla() {
        server.expect(requestTo(BASE_URL + "/pokemon/pikachu"))
                .andRespond(withServerError());

        assertThrows(PokeApiUnavailableException.class, () -> service.getPokemon("pikachu"));
    }
}
