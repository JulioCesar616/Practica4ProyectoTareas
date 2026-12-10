package com.ejemplos.ProyectoTareas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Tarea {
    @Id
    @GeneratedValue
    private Long id;
    private String titulo;
    private String descripcion;
    boolean realizada;


    public Tarea(){

    }
    public Tarea(String titulo, String descripcion, boolean realizada){
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.realizada = realizada;

    }
    public Boolean getRealizada(){return realizada;}

    @Override
    public String toString(){
        return "Tarea {" +
                "id" + id +
                ", titulo='" + titulo + '\'' +
                '}';
    }
}
