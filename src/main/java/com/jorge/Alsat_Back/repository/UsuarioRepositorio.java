package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UsuarioRepositorio implements IUsuarioRepositorio {

    private final NamedParameterJdbcTemplate namedTemplate;

    private final RowMapper<Usuario> rowMapper = (rs, rowNum) -> Usuario.builder()
            .id(rs.getInt("id"))
            .nombreCompleto(rs.getString("nombre_completo"))
            .email(rs.getString("email"))
            .contrasenaHash(rs.getString("contrasena_hash"))
            .avatarUrl(rs.getString("avatar_url"))
            .activo(rs.getBoolean("activo"))
            .emailVerificado(rs.getBoolean("email_verificado"))
            .idRol(rs.getInt("id_rol"))
            .creadoEn(rs.getTimestamp("creado_en").toLocalDateTime())
            .actualizadoEn(rs.getTimestamp("actualizado_en").toLocalDateTime())
            .build();

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = :email";
        MapSqlParameterSource params = new MapSqlParameterSource("email", email);
        return namedTemplate.query(sql, params, rowMapper).stream().findFirst();
    }

    @Override
    public Optional<Usuario> buscarPorId(Integer id) {
        String sql = "SELECT * FROM usuarios WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        return namedTemplate.query(sql, params, rowMapper).stream().findFirst();
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        String sql = """
                INSERT INTO usuarios (nombre_completo, email, contrasena_hash, avatar_url, activo, email_verificado, id_rol, creado_en, actualizado_en)
                VALUES (:nombreCompleto, :email, :contrasenaHash, :avatarUrl, :activo, :emailVerificado, :idRol, NOW(), NOW())
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombreCompleto", usuario.getNombreCompleto())
                .addValue("email", usuario.getEmail())
                .addValue("contrasenaHash", usuario.getContrasenaHash())
                .addValue("avatarUrl", usuario.getAvatarUrl())
                .addValue("activo", usuario.getActivo() != null ? usuario.getActivo() : true)
                .addValue("emailVerificado", usuario.getEmailVerificado() != null ? usuario.getEmailVerificado() : false)
                .addValue("idRol", usuario.getIdRol() != null ? usuario.getIdRol() : 1);

        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedTemplate.update(sql, params, keyHolder, new String[]{"id"});
        usuario.setId(keyHolder.getKey().intValue());
        return usuario;
    }

    @Override
    public boolean existePorEmail(String email) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = :email";
        MapSqlParameterSource params = new MapSqlParameterSource("email", email);
        Integer count = namedTemplate.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public String buscarNombreRolPorId(Integer idRol) {
        String sql = "SELECT nombre FROM roles WHERE id = :idRol";
        MapSqlParameterSource params = new MapSqlParameterSource("idRol", idRol);
        return namedTemplate.queryForObject(sql, params, String.class);
    }
}
