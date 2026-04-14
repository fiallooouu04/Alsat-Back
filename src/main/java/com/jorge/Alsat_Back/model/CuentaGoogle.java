package com.jorge.Alsat_Back.model;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaGoogle {
    private Integer id;
    private Integer idUsuario;
    private String googleId;
    private String emailGoogle;
    private String nombreGoogle;
    private String avatarGoogleUrl;
    private String tokenAcceso;
    private String tokenRefresco;
    private LocalDateTime expiraEn;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;
}
