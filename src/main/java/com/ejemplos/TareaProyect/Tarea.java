package com.ejemplos.TareaProyect;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descripcion;
    private Boolean realizada;

    public Tarea() {
    }

    public Tarea(String titulo, String descripcion, Boolean realizada) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.realizada = realizada;
    }

    public Boolean isRealizada() {
        return realizada;
    }

    @Override
    public String toString() {
        return "Tarea (" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ')';
    }
}

