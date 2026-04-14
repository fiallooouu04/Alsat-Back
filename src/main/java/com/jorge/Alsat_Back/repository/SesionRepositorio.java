package com.jorge.Alsat_Back.repository;

import com.jorge.Alsat_Back.model.Sesion;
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
public class SesionRepositorio implements ISesionRepositorio {

    private final NamedParameterJdbcTemplate namedTemplate;

    private final RowMapper<Sesion> rowMapper = (rs, rowNum) -> Sesion.builder()
            .id(rs.getInt("id"))
            .idUsuario(rs.getInt("id_usuario"))
            .tokenRefresco(rs.getString("token_refresco"))
            .ipDireccion(rs.getString("ip_direccion"))
            .agenteUsuario(rs.getString("agente_usuario"))
            .expiraEn(rs.getTimestamp("expira_en").toLocalDateTime())
            .creadoEn(rs.getTimestamp("creado_en").toLocalDateTime())
            .build();

    @Override
    public Sesion guardar(Sesion sesion) {
        String sql = """
                INSERT INTO sesiones (id_usuario, token_refresco, ip_direccion, agente_usuario, expira_en, creado_en)
                VALUES (:idUsuario, :tokenRefresco, :ipDireccion, :agenteUsuario, :expiraEn, NOW())
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idUsuario", sesion.getIdUsuario())
                .addValue("tokenRefresco", sesion.getTokenRefresco())
                .addValue("ipDireccion", sesion.getIpDireccion())
                .addValue("agenteUsuario", sesion.getAgenteUsuario())
                .addValue("expiraEn", Timestamp.valueOf(sesion.getExpiraEn()));

        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedTemplate.update(sql, params, keyHolder, new String[]{"id"});
        sesion.setId(keyHolder.getKey().intValue());
        return sesion;
    }

    @Override
    public Optional<Sesion> buscarPorTokenRefresco(String tokenRefresco) {
        String sql = "SELECT * FROM sesiones WHERE token_refresco = :tokenRefresco";
        MapSqlParameterSource params = new MapSqlParameterSource("tokenRefresco", tokenRefresco);
        return namedTemplate.query(sql, params, rowMapper).stream().findFirst();
    }

    @Override
    public void eliminarPorTokenRefresco(String tokenRefresco) {
        String sql = "DELETE FROM sesiones WHERE token_refresco = :tokenRefresco";
        namedTemplate.update(sql, new MapSqlParameterSource("tokenRefresco", tokenRefresco));
    }

    @Override
    public void eliminarPorIdUsuario(Integer idUsuario) {
        String sql = "DELETE FROM sesiones WHERE id_usuario = :idUsuario";
        namedTemplate.update(sql, new MapSqlParameterSource("idUsuario", idUsuario));
    }

    @Override
    public void eliminarExpiradas() {
        String sql = "DELETE FROM sesiones WHERE expira_en < NOW()";
        namedTemplate.update(sql, new MapSqlParameterSource());
    }
}
