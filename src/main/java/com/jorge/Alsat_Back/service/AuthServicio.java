package com.jorge.Alsat_Back.service;

import com.jorge.Alsat_Back.dto.*;
import com.jorge.Alsat_Back.model.CuentaGoogle;
import com.jorge.Alsat_Back.model.Sesion;
import com.jorge.Alsat_Back.model.Usuario;
import com.jorge.Alsat_Back.repository.ICuentaGoogleRepositorio;
import com.jorge.Alsat_Back.repository.ISesionRepositorio;
import com.jorge.Alsat_Back.repository.IUsuarioRepositorio;
import com.jorge.Alsat_Back.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServicio implements IAuthServicio {

    private final IUsuarioRepositorio usuarioRepositorio;
    private final ICuentaGoogleRepositorio cuentaGoogleRepositorio;
    private final ISesionRepositorio sesionRepositorio;
    private final JwtUtil jwtUtil;

    @Value("${google.client-id}")
    private String googleClientId;

    private static final int DIAS_EXPIRACION_REFRESH = 30;

    // ========================
    // Login con email y contraseña
    // ========================
    @Override
    public AuthResponse login(LoginRequest request, String ipDireccion, String agenteUsuario) {
        Usuario usuario = usuarioRepositorio.buscarPorEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (usuario.getContrasenaHash() == null) {
            throw new RuntimeException("Esta cuenta usa inicio de sesión con Google");
        }

        if (!BCrypt.checkpw(request.getContrasena(), usuario.getContrasenaHash())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        if (!usuario.getActivo()) {
            throw new RuntimeException("Cuenta desactivada");
        }

        String rolNombre = usuarioRepositorio.buscarNombreRolPorId(usuario.getIdRol());
        String token = jwtUtil.generarToken(usuario, rolNombre);
        String tokenRefresco = crearSesion(usuario.getId(), ipDireccion, agenteUsuario);

        return AuthResponse.builder()
                .token(token)
                .tokenRefresco(tokenRefresco)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol(rolNombre)
                .build();
    }

    // ========================
    // Registro con email y contraseña
    // ========================
    @Override
    public AuthResponse registro(RegistroRequest request, String ipDireccion, String agenteUsuario) {
        if (usuarioRepositorio.existePorEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        String hash = BCrypt.hashpw(request.getContrasena(), BCrypt.gensalt(12));

        Usuario usuario = Usuario.builder()
                .nombreCompleto(request.getNombreCompleto())
                .email(request.getEmail())
                .contrasenaHash(hash)
                .activo(true)
                .emailVerificado(false)
                .idRol(1)
                .build();

        usuario = usuarioRepositorio.guardar(usuario);

        String token = jwtUtil.generarToken(usuario, "Usuario");
        String tokenRefresco = crearSesion(usuario.getId(), ipDireccion, agenteUsuario);

        return AuthResponse.builder()
                .token(token)
                .tokenRefresco(tokenRefresco)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol("Usuario")
                .build();
    }

    // ========================
    // Login / Registro con Google
    // ========================
    @Override
    public AuthResponse loginGoogle(GoogleLoginRequest request, String ipDireccion, String agenteUsuario) {
        Map<String, Object> googleInfo = verificarTokenGoogle(request.getTokenId());

        String googleId = (String) googleInfo.get("sub");
        String email = (String) googleInfo.get("email");
        String nombre = (String) googleInfo.get("name");
        String avatar = (String) googleInfo.get("picture");

        Optional<CuentaGoogle> cuentaExistente = cuentaGoogleRepositorio.buscarPorGoogleId(googleId);

        Usuario usuario;

        if (cuentaExistente.isPresent()) {
            usuario = usuarioRepositorio.buscarPorId(cuentaExistente.get().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        } else {
            Optional<Usuario> usuarioPorEmail = usuarioRepositorio.buscarPorEmail(email);

            if (usuarioPorEmail.isPresent()) {
                usuario = usuarioPorEmail.get();
            } else {
                usuario = Usuario.builder()
                        .nombreCompleto(nombre)
                        .email(email)
                        .avatarUrl(avatar)
                        .activo(true)
                        .emailVerificado(true)
                        .idRol(1)
                        .build();
                usuario = usuarioRepositorio.guardar(usuario);
            }

            CuentaGoogle nuevaCuenta = CuentaGoogle.builder()
                    .idUsuario(usuario.getId())
                    .googleId(googleId)
                    .emailGoogle(email)
                    .nombreGoogle(nombre)
                    .avatarGoogleUrl(avatar)
                    .build();
            cuentaGoogleRepositorio.guardar(nuevaCuenta);
        }

        String rolNombre = usuarioRepositorio.buscarNombreRolPorId(usuario.getIdRol());
        String token = jwtUtil.generarToken(usuario, rolNombre);
        String tokenRefresco = crearSesion(usuario.getId(), ipDireccion, agenteUsuario);

        return AuthResponse.builder()
                .token(token)
                .tokenRefresco(tokenRefresco)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol(rolNombre)
                .build();
    }

    // ========================
    // Refrescar token JWT
    // ========================
    @Override
    public AuthResponse refrescarToken(String tokenRefresco, String ipDireccion, String agenteUsuario) {
        Sesion sesion = sesionRepositorio.buscarPorTokenRefresco(tokenRefresco)
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        if (sesion.getExpiraEn().isBefore(LocalDateTime.now())) {
            sesionRepositorio.eliminarPorTokenRefresco(tokenRefresco);
            throw new RuntimeException("Sesión expirada");
        }

        Usuario usuario = usuarioRepositorio.buscarPorId(sesion.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!usuario.getActivo()) {
            throw new RuntimeException("Cuenta desactivada");
        }

        // Eliminar sesión antigua y crear una nueva (rotación de token)
        sesionRepositorio.eliminarPorTokenRefresco(tokenRefresco);

        String rolNombre = usuarioRepositorio.buscarNombreRolPorId(usuario.getIdRol());
        String nuevoToken = jwtUtil.generarToken(usuario, rolNombre);
        String nuevoTokenRefresco = crearSesion(usuario.getId(), ipDireccion, agenteUsuario);

        return AuthResponse.builder()
                .token(nuevoToken)
                .tokenRefresco(nuevoTokenRefresco)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol(rolNombre)
                .build();
    }

    // ========================
    // Cerrar sesión
    // ========================
    @Override
    public void cerrarSesion(String tokenRefresco) {
        sesionRepositorio.eliminarPorTokenRefresco(tokenRefresco);
    }

    // ========================
    // Métodos privados
    // ========================
    private String crearSesion(Integer idUsuario, String ipDireccion, String agenteUsuario) {
        String tokenRefresco = UUID.randomUUID().toString();

        Sesion sesion = Sesion.builder()
                .idUsuario(idUsuario)
                .tokenRefresco(tokenRefresco)
                .ipDireccion(ipDireccion)
                .agenteUsuario(agenteUsuario)
                .expiraEn(LocalDateTime.now().plusDays(DIAS_EXPIRACION_REFRESH))
                .build();

        sesionRepositorio.guardar(sesion);
        return tokenRefresco;
    }

    private Map<String, Object> verificarTokenGoogle(String tokenId) {
        try {
            RestClient restClient = RestClient.create();

            Map<String, Object> response = restClient.get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token=" + tokenId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || !googleClientId.equals(response.get("aud"))) {
                throw new RuntimeException("Token de Google inválido");
            }

            return response;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar token de Google: " + e.getMessage());
        }
    }
}
