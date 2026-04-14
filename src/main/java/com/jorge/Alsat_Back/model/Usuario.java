package com.jorge.Alsat_Back.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    private Integer id;
    private String nombreCompleto;
    private String email;
    private String contrasenaHash;
    private String avatarUrl;
    private Boolean activo;
    private Boolean emailVerificado;
    private Integer idRol;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;
}
