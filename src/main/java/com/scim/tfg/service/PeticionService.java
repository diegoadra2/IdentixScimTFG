package com.scim.tfg.service;

import com.scim.tfg.entities.Peticion;
import com.scim.tfg.repository.PeticionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PeticionService {

    @Autowired
    private PeticionRepository peticionRepository;

    public List<Peticion> getAllPeticiones() {
        return peticionRepository.findAll();
    }

    public Peticion createPeticion(Peticion peticion) {
        return peticionRepository.save(peticion);
    }

    public Peticion updatePeticion(Integer id, Peticion updatedPeticion) {
        return peticionRepository.findById(id).map(peticionExistente -> {
            
            // El administrador solo altera el estado de la petición (ACEPTADA / RECHAZADA)
            if (updatedPeticion.getEstado() != null) {    	
                peticionExistente.setEstado(updatedPeticion.getEstado());
            }
            
            // Guardamos de forma segura sin tocar título, descripción, usuario ni fecha
            return peticionRepository.save(peticionExistente);
        }).orElseThrow(() -> new RuntimeException("Petición no encontrada con el id: " + id));
    }

    public void deletePeticion(Integer id) {
        
        peticionRepository.deleteById(id);
    }
}