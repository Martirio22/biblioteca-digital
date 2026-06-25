package com.tarea.svc_prestamos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tarea.svc_prestamos.model.Prestamo;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

}