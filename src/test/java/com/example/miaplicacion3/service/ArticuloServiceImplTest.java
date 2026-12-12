package com.example.miaplicacion3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.repository.IArticuloRepository;

@ExtendWith(MockitoExtension.class)
class ArticuloServiceImplTest {

    @Mock
    private IArticuloRepository repository;

    @InjectMocks
    private ArticuloServiceImpl service;

    private Articulo articulo(Long id) {
        Articulo a = new Articulo();
        a.setId(id);
        a.setNombre("Ratón");
        a.setCantidad(3);
        a.setEnstock(true);
        a.setPrecio(new BigDecimal("19.99"));
        return a;
    }

    @Test
    void findAllDevuelveLosArticulosOrdenadosPorId() {
        List<Articulo> esperados = List.of(articulo(1L), articulo(2L));
        when(repository.findAll(Sort.by("id"))).thenReturn(esperados);

        assertEquals(esperados, service.findAll());
    }

    @Test
    void findByIdDevuelveVacioSiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(service.findById(99L).isEmpty());
    }

    @Test
    void deleteByIdBorraSiExiste() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteById(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteByIdDevuelveFalseYNoBorraSiNoExiste() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.deleteById(99L));
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void saveDevuelveElArticuloGuardado() {
        Articulo nuevo = articulo(null);
        Articulo guardado = articulo(7L);
        when(repository.save(nuevo)).thenReturn(guardado);

        assertSame(guardado, service.save(nuevo));
    }
}
