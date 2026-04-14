package com.jorge.Alsat_Back.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRequest {
    private String nombreCompleto;
    private String email;
    private String contrasena;
}
