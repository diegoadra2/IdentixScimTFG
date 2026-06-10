package com.scim.tfg.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.scim.tfg.entities.Peticion;
import com.scim.tfg.entities.User;

public interface PeticionRepository extends JpaRepository<Peticion, Integer> {
   
}
