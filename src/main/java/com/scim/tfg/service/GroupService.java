package com.scim.tfg.service;

import com.scim.tfg.entities.Group;
import com.scim.tfg.entities.User;
import com.scim.tfg.repository.GroupRepository;
import com.scim.tfg.repository.UserRepository; 
import com.scim.tfg.scimAdapter.GroupResourceAdapter;
import com.scim.tfg.scimResources.GroupResource;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

// Clase de servicio que contiene la lógica de negocio para gestionar los grupos
@Service
public class GroupService {

    // Conexión con la base de datos de grupos
    @Autowired
    private GroupRepository groupRepository;

    // Conexión con la base de datos de usuarios
    @Autowired 
    private UserRepository userRepository;

    // Recupera todos los grupos y los transforma al formato SCIM
    public List<GroupResource> getAllGroups() {
        return groupRepository.findAll()
                .stream()
                .map(GroupResourceAdapter::toScim) // Conversión a SCIM
                .collect(Collectors.toList());
    }

    // Busca un grupo por su ID numérico; si no existe, lanza un error
    public GroupResource getGroupById(Integer id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grupo no encontrado con id: " + id));
        return GroupResourceAdapter.toScim(group);
    }

    // Guarda un nuevo grupo en la base de datos y lo devuelve en formato SCIM
    public GroupResource createGroup(Group group) {
        Group saved = groupRepository.save(group);
        return GroupResourceAdapter.toScim(saved);
    }

    // Modifica un grupo existente y actualiza la lista de usuarios asignados
    @Transactional // Asegura que si algo falla, no se guarde ningún cambio a medias
    public GroupResource updateGroup(Integer id, Group updatedGroup) {
        //Busca el grupo original en la base de datos
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grupo no encontrado con id: " + id));

        //Actualiza los datos básicos del grupo
        group.setNombre(updatedGroup.getNombre());
        group.setDescripcion(updatedGroup.getDescripcion());

        //Desvincula a todos los usuarios que pertenecían a este grupo antes de la actualización
        List<User> antiguos = userRepository.findAllByGrupo(group); 
        for (User u : antiguos) {
            u.setGrupo(null); // Se les quita el grupo
            userRepository.save(u); // Guarda el cambio del usuario en la base de datos
        }

        // Vincula el grupo a los nuevos usuarios recibidos en la petición
        if (updatedGroup.getUsuarios() != null) {
            for (User uRequest : updatedGroup.getUsuarios()) {
                // Verifica que el usuario realmente exista en el sistema
                User realUser = userRepository.findById(uRequest.getId())
                    .orElseThrow(() -> new RuntimeException("No existe el usuario " + uRequest.getId()));
                
                realUser.setGrupo(group); // Le asigna el grupo actual
                userRepository.save(realUser); // Guarda la nueva relación en la base de datos
            }
        }

        //Fuerza el guardado inmediato en la base de datos para refrescar la información
        groupRepository.flush(); 
        
        return GroupResourceAdapter.toScim(group);
    }

    // Elimina un grupo del sistema utilizando su ID
    public void deleteGroup(Integer id) {
        groupRepository.deleteById(id);
    }
}