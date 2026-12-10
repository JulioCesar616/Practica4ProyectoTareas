package com.ejemplos.ProyectoTareas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TareasRepositorio extends JpaRepository<Tarea,Long> {
 Optional<Tarea> findFirstByTitulo(String titulo);
}
