package com.example.miaplicacion3.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.service.IArticuloService;

@WebMvcTest(ArticuloRestController.class)
class ArticuloRestControllerTest {

    private static final String JSON_VALIDO =
            "{\"nombre\":\"Raton\",\"cantidad\":3,\"enstock\":true,\"precio\":19.99}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IArticuloService articuloService;

    private Articulo articulo(Long id) {
        Articulo a = new Articulo();
        a.setId(id);
        a.setNombre("Laptop");
        a.setCantidad(10);
        a.setEnstock(true);
        a.setPrecio(new BigDecimal("1200.50"));
        return a;
    }

    @Test
    void listaDevuelveTodosLosArticulos() throws Exception {
        when(articuloService.findAll()).thenReturn(List.of(articulo(1L), articulo(2L)));

        mockMvc.perform(get("/api/lista"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre").value("Laptop"));
    }

    @Test
    void unArticuloExistenteDevuelve200() throws Exception {
        when(articuloService.findById(1L)).thenReturn(Optional.of(articulo(1L)));

        mockMvc.perform(get("/api/articulo/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void unArticuloInexistenteDevuelve404() throws Exception {
        when(articuloService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/articulo/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearArticuloValidoDevuelve201() throws Exception {
        when(articuloService.save(any(Articulo.class))).thenAnswer(invocacion -> {
            Articulo guardado = invocacion.getArgument(0);
            guardado.setId(7L);
            return guardado;
        });

        mockMvc.perform(post("/api/articulo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void crearArticuloIgnoraElIdQueEnviaElCliente() throws Exception {
        when(articuloService.save(any(Articulo.class))).thenAnswer(invocacion -> {
            Articulo guardado = invocacion.getArgument(0);
            // Si el id del cliente (123) no se hubiera borrado, el servicio recibiría ese id
            guardado.setId(guardado.getId() == null ? 7L : guardado.getId());
            return guardado;
        });

        mockMvc.perform(post("/api/articulo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":123,\"nombre\":\"Raton\",\"cantidad\":3,\"enstock\":true,\"precio\":19.99}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void crearArticuloInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/articulo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\",\"cantidad\":-1,\"enstock\":true,\"precio\":-5}"))
                .andExpect(status().isBadRequest());

        verify(articuloService, never()).save(any(Articulo.class));
    }

    @Test
    void actualizarArticuloInexistenteDevuelve404() throws Exception {
        when(articuloService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/articulo/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarArticuloExistenteUsaElIdDeLaRuta() throws Exception {
        when(articuloService.findById(5L)).thenReturn(Optional.of(articulo(5L)));
        when(articuloService.save(any(Articulo.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        mockMvc.perform(put("/api/articulo/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void borrarArticuloExistenteDevuelve204() throws Exception {
        when(articuloService.deleteById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/articulo/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void borrarArticuloInexistenteDevuelve404() throws Exception {
        when(articuloService.deleteById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/articulo/99"))
                .andExpect(status().isNotFound());
    }
}
