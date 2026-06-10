package com.scim.tfg.controller;

import com.scim.tfg.entities.Peticion;
import com.scim.tfg.service.PeticionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/scim/v2/Peticiones")
public class PeticionController { // controller para la gestión de peticiones

    @Autowired
    private PeticionService peticionService;

    @GetMapping
    public List<Peticion> getAllPeticiones() {
        return peticionService.getAllPeticiones();
    }

    @PostMapping
    public Peticion createPeticion(@RequestBody Peticion peticion) {
        return peticionService.createPeticion(peticion);
    }

    @PutMapping("/{id}")
    public Peticion updatePeticion(@PathVariable Integer id, @RequestBody Peticion peticion) {
        return peticionService.updatePeticion(id, peticion);
    }

    @DeleteMapping("/{id}")
    public void deletePeticion(@PathVariable Integer id) {
        peticionService.deletePeticion(id);
    }
}


