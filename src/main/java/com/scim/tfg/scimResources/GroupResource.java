package com.scim.tfg.scimResources;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

// Molde de datos que define cómo se estructuran los grupos según el estándar SCIM para enviarlos o recibirlos por la API
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupResource {
    private String id;           // Identificador único del grupo en formato de texto
    private String displayName;  // Nombre visible del grupo
    private String description;  // Breve descripción de la función del grupo
    
    // Lista de usuarios que pertenecen a este grupo
    private List<Member> members;

    // Subclase interna para definir los datos básicos de cada miembro del grupo
    @Data
    @AllArgsConstructor
    public static class Member {
        private String value;    // Guarda el ID del usuario (así lo pide el estándar SCIM)
        private String display;  // Nombre completo del usuario para mostrar en pantalla
    }
}