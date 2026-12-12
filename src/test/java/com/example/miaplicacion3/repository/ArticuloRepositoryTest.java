package com.example.miaplicacion3.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.miaplicacion3.entity.Articulo;

@DataJpaTest
class ArticuloRepositoryTest {

    @Autowired
    private IArticuloRepository repository;

    @Test
    void guardaYRecuperaUnArticulo() {
        Articulo articulo = new Articulo();
        articulo.setNombre("Webcam");
        articulo.setCantidad(4);
        articulo.setEnstock(true);
        articulo.setPrecio(new BigDecimal("12.50"));

        Articulo guardado = repository.save(articulo);

        assertNotNull(guardado.getId());
        Articulo recuperado = repository.findById(guardado.getId()).orElseThrow();
        assertEquals("Webcam", recuperado.getNombre());
        assertEquals(0, new BigDecimal("12.50").compareTo(recuperado.getPrecio()));
    }
}
