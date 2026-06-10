package com.scim.tfg.controller;

import com.scim.tfg.entities.Group;
import com.scim.tfg.scimResources.GroupResource;
import com.scim.tfg.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/scim/v2/Groups")
public class GroupController { // Controller para la gestión de grupos
 
    @Autowired
    private GroupService groupService;

    @GetMapping
    public List<GroupResource> getAllGroups() {
        return groupService.getAllGroups();
    }

    @GetMapping("/{id}")
    public GroupResource getGroupById(@PathVariable Integer id) {
        return groupService.getGroupById(id);
    }

    @PostMapping
    public GroupResource createGroup(@RequestBody Group group) {
        return groupService.createGroup(group);
    }

    @PutMapping("/{id}")
    public GroupResource updateGroup(@PathVariable Integer id, @RequestBody Group group) {
        return groupService.updateGroup(id, group);
    }

    @DeleteMapping("/{id}")
    public void deleteGroup(@PathVariable Integer id) {
        groupService.deleteGroup(id);
    }
}