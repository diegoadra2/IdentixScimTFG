package com.scim.tfg.service;

import com.scim.tfg.entities.Auth;
import com.scim.tfg.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AuthRepository authRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //Buscamos en tu tabla auth
        Auth auth = authRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado en la tabla auth: " + username));

        // Miramos el rol que tiene asignado el usuario vinculado en la tabla users
        String miRol = (auth.getUsuario() != null && auth.getUsuario().getRol() != null) 
                ? auth.getUsuario().getRol() 
                : "USER";
        
        // Forzamos mayúsculas para evitar fallos de coincidencia ("Admin" -> "ADMIN")
        String roleToSpring = miRol.toUpperCase().equals("ADMIN") ? "ADMIN" : "USER";

        // Le devolvemos el usuario protegido a Spring Security usando authorities estrictos
        return User.builder()
                .username(auth.getUsername())
                .password(auth.getPassword_hash()) 
                .authorities("ROLE_" + roleToSpring) 
                .build();
    }
}