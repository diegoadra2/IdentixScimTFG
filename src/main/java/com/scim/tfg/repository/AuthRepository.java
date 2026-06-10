package com.scim.tfg.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.scim.tfg.entities.Auth;
import java.util.Optional; 

public interface AuthRepository extends JpaRepository<Auth, Integer> {
    Optional<Auth> findByUsername(String username); 
}