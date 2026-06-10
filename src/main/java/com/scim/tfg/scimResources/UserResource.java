package com.scim.tfg.scimResources;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

//Molde de datos que define cómo se estructura un usuario según el estándar SCIM para la API
@Data                   
@NoArgsConstructor      
@AllArgsConstructor     
public class UserResource {
    private String id;
    private String userName;
    private String firstName;
    private String lastName;
    private String province;
    private Boolean active;
    private String rol;         
    private String groupId;
    private String groupName;
    private String password;   
}