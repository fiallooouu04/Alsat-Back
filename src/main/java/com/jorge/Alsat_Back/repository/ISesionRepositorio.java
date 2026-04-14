package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.Sesion;
import java.util.Optional;

public interface ISesionRepositorio {
    Sesion guardar(Sesion sesion);
    Optional<Sesion> buscarPorTokenRefresco(String tokenRefresco);
    void eliminarPorTokenRefresco(String tokenRefresco);
    void eliminarPorIdUsuario(Integer idUsuario);
    void eliminarExpiradas();
}
