package com.curso.torrefacao.domain;

import liquibase.integration.spring.SpringLiquibase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("test")
class MigracaoAula06Test {

    @Autowired
    private DataSource dataSource;

    @Test
    void devePreservarLoteExistenteAoAplicarEvolucaoDoModelo() throws Exception {
        String schema = "migracao_aula06_" + UUID.randomUUID().toString().replace("-", "");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        jdbc.execute("CREATE SCHEMA " + schema);
        try {
            executarLiquibase(
                    schema,
                    "classpath:db/changelog/db.changelog-antes-aula-06.yaml");

            Long perfilId = jdbc.queryForObject(
                    "INSERT INTO " + schema + ".perfil_torra (nome, status) " +
                            "VALUES ('Torra histórica', 'ATIVO') RETURNING id",
                    Long.class);

            jdbc.update(
                    "INSERT INTO " + schema + ".lote_cafe " +
                            "(codigo_lote, descricao, peso_disponivel, preco_por_quilograma, " +
                            "data_torra, status, perfil_torra_id) " +
                            "VALUES ('LOTE-ANTES-003', 'Lote preservado', 7.500, 61.90, " +
                            "DATE '2026-08-15', 'ATIVO', ?)",
                    perfilId);

            executarLiquibase(
                    schema,
                    "classpath:db/changelog/changes/003-produtor-cafe-e-peso-minimo.yaml");

            BigDecimal pesoMinimo = jdbc.queryForObject(
                    "SELECT peso_minimo FROM " + schema +
                            ".lote_cafe WHERE codigo_lote = 'LOTE-ANTES-003'",
                    BigDecimal.class);
            Long produtorId = jdbc.queryForObject(
                    "SELECT produtor_cafe_id FROM " + schema +
                            ".lote_cafe WHERE codigo_lote = 'LOTE-ANTES-003'",
                    Long.class);
            Integer quantidade = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM " + schema +
                            ".lote_cafe WHERE codigo_lote = 'LOTE-ANTES-003'",
                    Integer.class);

            assertEquals(1, quantidade);
            assertEquals(0, pesoMinimo.compareTo(BigDecimal.ZERO));
            assertNull(produtorId);
        } finally {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    private void executarLiquibase(String schema, String changelog) throws Exception {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog(changelog);
        liquibase.setDefaultSchema(schema);
        liquibase.setLiquibaseSchema(schema);
        liquibase.afterPropertiesSet();
    }
}
