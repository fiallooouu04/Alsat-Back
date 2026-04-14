package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.CuentaGoogle;
import java.util.Optional;

public interface ICuentaGoogleRepositorio {
    Optional<CuentaGoogle> buscarPorGoogleId(String googleId);
    CuentaGoogle guardar(CuentaGoogle cuentaGoogle);
}
