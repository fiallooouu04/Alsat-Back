package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.CuentaGoogle;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CuentaGoogleRepositorio implements ICuentaGoogleRepositorio {

    private final NamedParameterJdbcTemplate namedTemplate;

    private final RowMapper<CuentaGoogle> rowMapper = (rs, rowNum) -> {
        Timestamp expiraEn = rs.getTimestamp("expira_en");
        return CuentaGoogle.builder()
                .id(rs.getInt("id"))
                .idUsuario(rs.getInt("id_usuario"))
                .googleId(rs.getString("google_id"))
                .emailGoogle(rs.getString("email_google"))
                .nombreGoogle(rs.getString("nombre_google"))
                .avatarGoogleUrl(rs.getString("avatar_google_url"))
                .tokenAcceso(rs.getString("token_acceso"))
                .tokenRefresco(rs.getString("token_refresco"))
                .expiraEn(expiraEn != null ? expiraEn.toLocalDateTime() : null)
                .creadoEn(rs.getTimestamp("creado_en").toLocalDateTime())
                .actualizadoEn(rs.getTimestamp("actualizado_en").toLocalDateTime())
                .build();
    };

    @Override
    public Optional<CuentaGoogle> buscarPorGoogleId(String googleId) {
        String sql = "SELECT * FROM cuentas_google WHERE google_id = :googleId";
        MapSqlParameterSource params = new MapSqlParameterSource("googleId", googleId);
        return namedTemplate.query(sql, params, rowMapper).stream().findFirst();
    }

    @Override
    public CuentaGoogle guardar(CuentaGoogle cuentaGoogle) {
        String sql = """
                INSERT INTO cuentas_google (id_usuario, google_id, email_google, nombre_google, avatar_google_url, creado_en, actualizado_en)
                VALUES (:idUsuario, :googleId, :emailGoogle, :nombreGoogle, :avatarGoogleUrl, NOW(), NOW())
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idUsuario", cuentaGoogle.getIdUsuario())
                .addValue("googleId", cuentaGoogle.getGoogleId())
                .addValue("emailGoogle", cuentaGoogle.getEmailGoogle())
                .addValue("nombreGoogle", cuentaGoogle.getNombreGoogle())
                .addValue("avatarGoogleUrl", cuentaGoogle.getAvatarGoogleUrl());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedTemplate.update(sql, params, keyHolder, new String[]{"id"});
        cuentaGoogle.setId(keyHolder.getKey().intValue());
        return cuentaGoogle;
    }
}
