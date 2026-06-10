package com.scim.tfg.scimAdapter;

import com.scim.tfg.entities.Group;
import com.scim.tfg.scimResources.GroupResource;
import java.util.stream.Collectors; 
import java.util.List;

// Clase encargada de transformar los datos de un grupo de la base de datos al formato estándar de SCIM
public class GroupResourceAdapter {
    
    // Convierte una entidad de tipo Group a un objeto GroupResource (formato SCIM)
    public static GroupResource toScim(Group group) {
        // Si el grupo que llega está vacío, no hace nada y devuelve nulo
        if (group == null) return null;

        // Crea el nuevo objeto para la respuesta SCIM y copia los datos básicos del grupo
        GroupResource scimGroup = new GroupResource();
        scimGroup.setId(group.getId() != null ? group.getId().toString() : null); // Pasa el ID a texto
        scimGroup.setDisplayName(group.getNombre()); // Copia el nombre del grupo
        scimGroup.setDescription(group.getDescripcion()); // Copia la descripción

        // Si el grupo tiene usuarios asignados, los transforma en una lista de miembros para SCIM
        if (group.getUsuarios() != null) {
            List<GroupResource.Member> members = group.getUsuarios().stream()
                .map(user -> new GroupResource.Member(
                    user.getId().toString(), // Guarda el ID del usuario en texto
                    user.getNombre() + " " + (user.getApellido1() != null ? user.getApellido1() : "") // Junta nombre y primer apellido
                ))
                .collect(Collectors.toList()); // Agrupa todos los miembros creados en una lista
            
            scimGroup.setMembers(members); // Añade la lista de miembros al grupo SCIM
        }

        return scimGroup;
    }
}