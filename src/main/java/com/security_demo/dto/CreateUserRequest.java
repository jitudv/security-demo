package com.security_demo.dto;

import lombok.*;

import java.util.*;

@Setter
@Getter
public class CreateUserRequest {
    private String username;
    private String password;
    private String email;
    private String mobile;
    private List<String> roles;
}

