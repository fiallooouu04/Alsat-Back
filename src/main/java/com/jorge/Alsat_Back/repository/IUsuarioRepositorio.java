package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.Usuario;
import java.util.Optional;

public interface IUsuarioRepositorio {
    Optional<Usuario> buscarPorEmail(String email);
    Optional<Usuario> buscarPorId(Integer id);
    Usuario guardar(Usuario usuario);
    boolean existePorEmail(String email);
    String buscarNombreRolPorId(Integer idRol);
}
