package com.tarea.svc_miembros.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tarea.svc_miembros.model.Miembro;

public interface MiembroRepository extends JpaRepository<Miembro, Long> {

}