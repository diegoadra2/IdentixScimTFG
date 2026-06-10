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
@Table(name = "peticiones")
public class Peticion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private User usuario;

    @Column(length = 100)
    private String titulo; 

    @Column(length = 500)
    private String descripcion; 

    @Column(length = 20)
    private String estado; 

    private LocalDateTime creadoEn;

   
    @PrePersist
    protected void onCreate() {
        if (this.estado == null) {
            this.estado = "PENDIENTE";
        }
        if (this.creadoEn == null) {
            this.creadoEn = LocalDateTime.now();
        }
    }
}
