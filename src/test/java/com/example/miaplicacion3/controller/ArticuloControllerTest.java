package com.example.miaplicacion3.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.service.IArticuloService;

@WebMvcTest(ArticuloController.class)
class ArticuloControllerTest {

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
    void listaMuestraLaVistaConLosArticulos() throws Exception {
        when(articuloService.findAll()).thenReturn(List.of(articulo(1L)));

        mockMvc.perform(get("/articulo/lista"))
                .andExpect(status().isOk())
                .andExpect(view().name("articulo/todos"))
                .andExpect(model().attributeExists("listaArticulos"));
    }

    @Test
    void verUnArticuloExistente() throws Exception {
        when(articuloService.findById(1L)).thenReturn(Optional.of(articulo(1L)));

        mockMvc.perform(get("/articulo/id/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("articulo/uno"));
    }

    @Test
    void verUnArticuloInexistenteDevuelve404() throws Exception {
        when(articuloService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/articulo/id/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void formularioDeAltaSeMuestraVacio() throws Exception {
        mockMvc.perform(get("/articulo/form"))
                .andExpect(status().isOk())
                .andExpect(view().name("articulo/form"));
    }

    @Test
    void guardarConDatosInvalidosVuelveAlFormularioConErrores() throws Exception {
        mockMvc.perform(post("/articulo/form")
                .param("nombre", "")
                .param("cantidad", "-1")
                .param("precio", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("articulo/form"))
                .andExpect(model().attributeHasFieldErrors("articulo", "nombre", "cantidad", "precio"));

        verify(articuloService, never()).save(any(Articulo.class));
    }

    @Test
    void guardarConUnNumeroMalEscritoMuestraErrorEnLugarDeRomper() throws Exception {
        mockMvc.perform(post("/articulo/form")
                .param("nombre", "Raton")
                .param("cantidad", "abc")
                .param("precio", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("articulo/form"))
                .andExpect(model().attributeHasFieldErrors("articulo", "cantidad"));
    }

    @Test
    void guardarConDatosValidosRedirigeALaLista() throws Exception {
        mockMvc.perform(post("/articulo/form")
                .param("nombre", "Raton")
                .param("cantidad", "3")
                .param("enstock", "true")
                .param("precio", "19.99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/articulo/lista"));

        verify(articuloService).save(any(Articulo.class));
    }

    @Test
    void borrarRedirigeALaListaSoloPorPost() throws Exception {
        when(articuloService.deleteById(1L)).thenReturn(true);

        mockMvc.perform(post("/articulo/borrar/id/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/articulo/lista"));

        // Un GET ya no borra nada
        mockMvc.perform(get("/articulo/borrar/id/1"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void borrarUnArticuloInexistenteDevuelve404() throws Exception {
        when(articuloService.deleteById(99L)).thenReturn(false);

        mockMvc.perform(post("/articulo/borrar/id/99"))
                .andExpect(status().isNotFound());
    }
}
