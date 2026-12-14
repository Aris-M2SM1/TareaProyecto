package com.ejemplos.TareaProyect;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TareaRepositoria extends JpaRepository<Tarea, Long>
{
List<Tarea> findByTituloContainingIgnoreCase(String texto);
List<Tarea> findByRealizada(Boolean realizada);
}
