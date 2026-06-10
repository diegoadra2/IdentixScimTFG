package com.scim.tfg.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scim.tfg.entities.Group;
import com.scim.tfg.entities.User;

public interface UserRepository extends JpaRepository<User, Integer> {
	List<User> findAllByGrupo(Group grupo);
}
