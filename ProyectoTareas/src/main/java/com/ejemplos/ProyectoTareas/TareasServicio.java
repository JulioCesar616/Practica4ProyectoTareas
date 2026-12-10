package com.ejemplos.ProyectoTareas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareasServicio {
    @Autowired
    private TareasRepositorio tareasRepositorio;

    public List<Tarea> findAll(){
        return tareasRepositorio.findAll();
    }

    public void save(Tarea tarea){
        tareasRepositorio.save(tarea);
    }

    public void delete(Long idTarea){
        tareasRepositorio.deleteById(idTarea);
    }

    //Método para encontrar una tarea por su id
    public Tarea findById(Long idTarea){
        return tareasRepositorio.findById(idTarea)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }

    //Método para actualizar una tarea ya existente
    public void update(Long idTarea, Tarea tareaActualizada){
        Optional<Tarea> tareaExistente = tareasRepositorio.findById(idTarea);
        if (tareaExistente.isPresent()){
            tareaExistente.get().setTitulo(tareaActualizada.getTitulo());
            tareaExistente.get().setDescripcion(tareaActualizada.getDescripcion());
            tareaExistente.get().setRealizada (tareaActualizada.getRealizada());
            tareasRepositorio.save(tareaExistente.get());
        }
    }
    public Tarea findByTitulo(String titulo){
        return tareasRepositorio.findFirstByTitulo(titulo)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }
}
