package com.codeecom.ecomalirio2.dto;


import com.codeecom.ecomalirio2.enums.UserRole;
import lombok.Data;

@Data
public class UserDto {

    private Long id;

    private  String email;

    private String name;

    private UserRole userRole;
}
