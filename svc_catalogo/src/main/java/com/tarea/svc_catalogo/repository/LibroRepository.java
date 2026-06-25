package com.tarea.svc_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tarea.svc_catalogo.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {

}