package com.scim.tfg.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data                   
@NoArgsConstructor      
@AllArgsConstructor    
@Entity
@Table(name = "auth")
public class Auth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id", unique = true)
    private User usuario;

    @Column(length = 50, nullable = false)
    private String username;

    @Column(length = 255, nullable = false)
    private String password_hash;

    @Column(length = 255)
    private String token;

    @Column(length = 50)
    private String tipo_autenticacion;

    private LocalDateTime creado_en;
    private LocalDateTime actualizado_en;
}
