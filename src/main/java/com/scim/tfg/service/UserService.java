package com.scim.tfg.service;

import com.scim.tfg.entities.User;
import com.scim.tfg.entities.Auth;
import com.scim.tfg.repository.UserRepository;
import com.scim.tfg.repository.AuthRepository;
import com.scim.tfg.scimAdapter.UserResourceAdapter;
import com.scim.tfg.scimResources.UserResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

// Clase de servicio que contiene la lógica de negocio para gestionar los usuarios y sus credenciales
@Service
public class UserService {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthRepository authRepository; 
   
    @Autowired
    private PasswordEncoder passwordEncoder; 

    // Obtiene todos los usuarios del sistema y los pasa al formato SCIM
    public List<UserResource> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResourceAdapter::toScim) // Conversión a SCIM
                .collect(Collectors.toList());
    }

    // Busca un usuario por su ID; si no lo encuentra, da un error
    public UserResource getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        return UserResourceAdapter.toScim(user);
    }

    // Crea un usuario nuevo en el sistema junto con sus datos de acceso seguro
    @Transactional // Si falla la creación del usuario o de la contraseña, se cancela todo
    public UserResource createUser(UserResource scimUser) {
      
        // Transforma el usuario SCIM recibido a entidad y lo guarda en la tabla de usuarios
        User userEntity = UserResourceAdapter.toEntity(scimUser);
        User savedUser = userRepository.save(userEntity);

        // Controla la contraseña: si no viene ninguna, le asigna una por defecto
        String plainPassword = scimUser.getPassword();
        if (plainPassword == null || plainPassword.isEmpty()) {
            plainPassword = "Temporal2026!"; 
        }

        // Crea el registro de autenticación vinculado al usuario guardado
        Auth authEntity = new Auth();
        authEntity.setUsuario(savedUser); // Vincula la clave foránea
        authEntity.setUsername(savedUser.getNombreUsuario());
        authEntity.setPassword_hash(passwordEncoder.encode(plainPassword)); // Encripta la contraseña
        authEntity.setTipo_autenticacion("BASIC");
        authEntity.setCreado_en(LocalDateTime.now());
        authEntity.setActualizado_en(LocalDateTime.now());

        // Guarda las credenciales en la tabla de autenticación
        authRepository.save(authEntity);

        return UserResourceAdapter.toScim(savedUser);
    }

    // Actualiza los datos de un usuario y sincroniza su nombre de acceso
    @Transactional
    public UserResource updateUser(Integer id, User updatedUser) {
        //Busca el usuario actual en la base de datos
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        
        // Actualiza los campos del perfil con los nuevos datos recibidos
        user.setNombreUsuario(updatedUser.getNombreUsuario());
        user.setNombre(updatedUser.getNombre());
        user.setApellido1(updatedUser.getApellido1());
        user.setApellido2(updatedUser.getApellido2());
        user.setProvincia(updatedUser.getProvincia());
        user.setEstado(updatedUser.getEstado());
        user.setGrupo(updatedUser.getGrupo());
        user.setRol(updatedUser.getRol());
        
        //Si el usuario cambia su alias, lo actualiza también en la tabla de credenciales
        authRepository.findByUsername(user.getNombreUsuario()).ifPresent(auth -> {
            auth.setUsername(updatedUser.getNombreUsuario());
            auth.setActualizado_en(LocalDateTime.now());
            authRepository.save(auth);
        });

        // Guarda los cambios del perfil en la base de datos
        User saved = userRepository.save(user);
        return UserResourceAdapter.toScim(saved);
    }

    // Elimina por completo a un usuario y sus credenciales asociadas
    @Transactional
    public void deleteUser(Integer id) {
        // Busca si el usuario existe
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            // Borra primero sus credenciales en la tabla de autenticación para evitar errores de claves
            authRepository.findByUsername(user.getNombreUsuario()).ifPresent(authRepository::delete);
            //Borra el perfil del usuario de la tabla principal
            userRepository.delete(user);
        }
    }
}