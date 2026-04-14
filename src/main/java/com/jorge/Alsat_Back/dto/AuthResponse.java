package com.jorge.Alsat_Back.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String tokenRefresco;
    private String nombreCompleto;
    private String email;
    private String rol;
}
