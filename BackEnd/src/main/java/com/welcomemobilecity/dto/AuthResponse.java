package com.welcomemobilecity.dto;

import com.welcomemobilecity.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    
    private String token;
    private User user;
}
