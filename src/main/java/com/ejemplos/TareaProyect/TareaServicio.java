package com.ejemplos.TareaProyect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareaServicio {
    @Autowired
    private TareaRepositoria tareaRepositoria;
     public List<Tarea> findAll(){
         return tareaRepositoria.findAll();
     }
     public void save(Tarea Tarea){
         tareaRepositoria.save(Tarea);
     }
     public void  delete(Long idTarea){
          tareaRepositoria.deleteById(idTarea);
     }
     // Método para encontrar una Tarea por su id
     public Tarea findById(Long idTarea){
         return tareaRepositoria.findById(idTarea) .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
     }
     // Metodo para actualizar una tarea existente
    public void update(Long idTarea, Tarea tareaActualizada){
         Optional<Tarea> tareaExistente = tareaRepositoria.findById(idTarea);
         if (tareaExistente.isPresent()){
             tareaExistente.get().setTitulo(tareaActualizada.getTitulo());
tareaExistente.get().setDescripcion(tareaActualizada.getDescripcion());

tareaExistente.get().setRealizada(tareaActualizada.getRealizada());
             tareaRepositoria.save(tareaExistente.get());
         }
    }
    public List<Tarea> buscarPorTitulo(String texto){
         return tareaRepositoria.findByTituloContainingIgnoreCase(texto);
    }
    public List<Tarea> listarTodas(){
         return tareaRepositoria.findAll();
    }
    public List<Tarea> filtrarPorEstado(Boolean realizada){
         return tareaRepositoria.findByRealizada(realizada);
    }
}
