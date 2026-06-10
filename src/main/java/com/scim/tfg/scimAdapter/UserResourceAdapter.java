package com.scim.tfg.scimAdapter;

import com.scim.tfg.entities.User;
import com.scim.tfg.entities.Group;
import com.scim.tfg.scimResources.UserResource;

// Clase para convertir los datos de los usuarios entre el formato de la base de datos y el estándar SCIM
public class UserResourceAdapter {

    // Convierte un Usuario de la base de datos al formato estándar SCIM (para enviar hacia afuera)
    public static UserResource toScim(User user) {
        // Si el usuario viene vacío, no hace nada
        if (user == null) return null;
        
        UserResource scimUser = new UserResource();
        scimUser.setId(user.getId() != null ? user.getId().toString() : null); // Pasa el ID a texto
        scimUser.setUserName(user.getNombreUsuario()); // Nombre de cuenta
        scimUser.setFirstName(user.getNombre()); // Nombre de pila
        
        // Junta los dos apellidos de la base de datos en un solo campo de texto para SCIM
        String ap1 = user.getApellido1() != null ? user.getApellido1() : "";
        String ap2 = user.getApellido2() != null ? user.getApellido2() : "";
        scimUser.setLastName((ap1 + " " + ap2).trim());
        
        // Asigna el rol, si no tiene le pone "USER" por defecto
        scimUser.setRol((user.getRol() != null && !user.getRol().isEmpty()) ? user.getRol() : "USER");
        scimUser.setProvince(user.getProvincia()); // Provincia
        scimUser.setActive(user.getEstado() != null ? user.getEstado() : false); // Estado activo/inactivo

        // Si el usuario pertenece a un grupo, copia los datos del grupo al formato SCIM
        if (user.getGrupo() != null) {
            scimUser.setGroupId(user.getGrupo().getId().toString());
            scimUser.setGroupName(user.getGrupo().getNombre());
        }
        return scimUser;
    }

   // Convierte un usuario en formato SCIM a una entidad de base de datos (para guardar los datos recibidos)
    public static User toEntity(UserResource scimUser) {
        // Si no llegan datos, no hace nada
        if (scimUser == null) return null;
        
        User user = new User();
        // Convierte el ID de texto a número para la base de datos
        if (scimUser.getId() != null) {
            user.setId(Integer.parseInt(scimUser.getId()));
        }
        user.setNombreUsuario(scimUser.getUserName());
        user.setNombre(scimUser.getFirstName());
        
        // Separa el texto de apellidos de SCIM para rellenar el primer y segundo apellido en la base de datos
        if (scimUser.getLastName() != null) {
            String[] tokens = scimUser.getLastName().split(" ", 2);
            user.setApellido1(tokens[0]); // El primer trozo es el apellido 1
            if (tokens.length > 1) user.setApellido2(tokens[1]); // El resto es el apellido 2
        }
        
        user.setProvincia(scimUser.getProvince());
        user.setEstado(scimUser.getActive() != null ? scimUser.getActive() : true); // Si no viene estado, se activa por defecto
        user.setRol(scimUser.getRol() != null ? scimUser.getRol() : "USER");
        
        // Si en SCIM viene un ID de grupo, crea el objeto grupo numérico y se lo asigna al usuario
        if (scimUser.getGroupId() != null && !scimUser.getGroupId().isEmpty()) {
            Group group = new Group();
            group.setId(Integer.parseInt(scimUser.getGroupId()));
            user.setGrupo(group);
        }
        
        return user;
    }
}