package com.scim.tfg.controller;

import com.scim.tfg.entities.User;
import com.scim.tfg.scimResources.UserResource;
import com.scim.tfg.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/scim/v2/Users")
public class UserController { // controller para la gestión del usuario

    @Autowired
    private UserService userService;

    @GetMapping
    public List<UserResource> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserResource getUserById(@PathVariable Integer id) {
        return userService.getUserById(id);
    }

    @PostMapping
    public UserResource createUser(@RequestBody UserResource userResource) {
        return userService.createUser(userResource);
    }

    @PutMapping("/{id}")
    public UserResource updateUser(@PathVariable Integer id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }
}
