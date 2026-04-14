package com.jorge.Alsat_Back.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sesion {
    private Integer id;
    private Integer idUsuario;
    private String tokenRefresco;
    private String ipDireccion;
    private String agenteUsuario;
    private LocalDateTime expiraEn;
    private LocalDateTime creadoEn;
}
