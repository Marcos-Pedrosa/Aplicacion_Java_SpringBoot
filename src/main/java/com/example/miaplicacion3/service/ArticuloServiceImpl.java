package com.example.miaplicacion3.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.repository.IArticuloRepository;

@Service
@Transactional(readOnly = true)
public class ArticuloServiceImpl implements IArticuloService {

    private final IArticuloRepository articuloRepository;

    public ArticuloServiceImpl(IArticuloRepository articuloRepository) {
        this.articuloRepository = articuloRepository;
    }

    @Override
    public List<Articulo> findAll() {
        return articuloRepository.findAll(Sort.by("id"));
    }

    @Override
    public Optional<Articulo> findById(Long id) {
        return articuloRepository.findById(id);
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        if (!articuloRepository.existsById(id)) {
            return false;
        }
        articuloRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional
    public Articulo save(Articulo articulo) {
        return articuloRepository.save(articulo);
    }
}
