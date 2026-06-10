package com.scim.tfg.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data                   
@NoArgsConstructor      
@AllArgsConstructor    
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre_usuario", length = 50, nullable = false)
    private String nombreUsuario; 

    @Column(length = 50)
    private String nombre;

    @Column(length = 50)
    private String apellido1;

    @Column(length = 50)
    private String apellido2;

    @Column(length = 50)
    private String provincia;

    @Column(nullable = false)
    private Boolean estado;

    @Column(name = "rol")
    private String rol = "USER";

    @ManyToOne
    @JoinColumn(name = "grupo_id")
    private Group grupo;
}