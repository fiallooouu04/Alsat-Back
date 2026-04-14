package com.jorge.Alsat_Back.service;

import com.jorge.Alsat_Back.dto.*;

public interface IAuthServicio {
    AuthResponse login(LoginRequest request, String ipDireccion, String agenteUsuario);
    AuthResponse registro(RegistroRequest request, String ipDireccion, String agenteUsuario);
    AuthResponse loginGoogle(GoogleLoginRequest request, String ipDireccion, String agenteUsuario);
    AuthResponse refrescarToken(String tokenRefresco, String ipDireccion, String agenteUsuario);
    void cerrarSesion(String tokenRefresco);
}
