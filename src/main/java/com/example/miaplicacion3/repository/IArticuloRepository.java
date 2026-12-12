package com.example.miaplicacion3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.miaplicacion3.entity.Articulo;

public interface IArticuloRepository extends JpaRepository<Articulo, Long> {

}
