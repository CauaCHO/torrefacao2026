package com.curso.torrefacao.domain;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void devePersistirERelerPerfilLoteEProdutor() {
        PerfilTorra perfil = new PerfilTorra("Torra média");
        ProdutorCafe produtor = new ProdutorCafe(
                "Fazenda Serra Azul",
                "12345678000190");
        LoteCafe lote = new LoteCafe(
                "LCF-PERSISTENCIA-001",
                "Mantiqueira Doce",
                new BigDecimal("18.500"),
                new BigDecimal("62.90"),
                LocalDate.of(2026, 8, 15));

        perfil.adicionarLote(lote);
        lote.associarProdutor(produtor);

        entityManager.persist(perfil);
        entityManager.persist(produtor);
        entityManager.persist(lote);
        entityManager.flush();

        Long loteId = lote.getId();
        entityManager.clear();

        LoteCafe loteRecuperado = entityManager.find(LoteCafe.class, loteId);

        assertNotNull(loteRecuperado);
        assertEquals("Mantiqueira Doce", loteRecuperado.getDescricao());
        assertEquals("Torra média", loteRecuperado.getPerfilTorra().getNome());
        assertEquals("Fazenda Serra Azul", loteRecuperado.getProdutorCafe().getNome());
        assertEquals(Status.ATIVO, loteRecuperado.getStatus());
    }

    @Test
    void deveRegistrarTodosOsChangeSetsDoCurso() {
        Integer quantidade = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM databasechangelog",
                Integer.class);

        assertEquals(17, quantidade);
    }

    @Test
    @Transactional
    void bancoDeveImpedirCodigoDeLoteDuplicado() {
        Long perfilId = inserirPerfilDiretamente("Perfil para unicidade");

        inserirLoteDiretamente(
                perfilId,
                "LOTE-REPETIDO",
                "Primeiro lote",
                "1.000",
                "10.00");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirLoteDiretamente(
                        perfilId,
                        "LOTE-REPETIDO",
                        "Segundo lote",
                        "1.000",
                        "20.00"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirPesoDisponivelNegativo() {
        Long perfilId = inserirPerfilDiretamente("Perfil para peso");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirLoteDiretamente(
                        perfilId,
                        "LOTE-PESO-NEGATIVO",
                        "Lote inválido",
                        "-1.000",
                        "10.00"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirCnpjDeProdutorDuplicado() {
        inserirProdutorDiretamente("Primeiro produtor", "99999999000199");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirProdutorDiretamente(
                        "Segundo produtor",
                        "99999999000199"));
    }

    private Long inserirPerfilDiretamente(String nome) {
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO perfil_torra (nome, status)
                VALUES (?, 'ATIVO')
                RETURNING id
                """,
                Long.class,
                nome);
    }

    private Long inserirProdutorDiretamente(String nome, String cnpj) {
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO produtor_cafe (nome, cnpj, status)
                VALUES (?, ?, 'ATIVO')
                RETURNING id
                """,
                Long.class,
                nome,
                cnpj);
    }

    private void inserirLoteDiretamente(
            Long perfilId,
            String codigoLote,
            String descricao,
            String pesoDisponivel,
            String precoPorQuilograma) {
        jdbcTemplate.update(
                """
                INSERT INTO lote_cafe (
                    codigo_lote,
                    descricao,
                    peso_disponivel,
                    preco_por_quilograma,
                    peso_minimo,
                    data_torra,
                    status,
                    perfil_torra_id
                )
                VALUES (?, ?, CAST(? AS NUMERIC), CAST(? AS NUMERIC), 0, DATE '2026-08-15', 'ATIVO', ?)
                """,
                codigoLote,
                descricao,
                pesoDisponivel,
                precoPorQuilograma,
                perfilId);
    }
}
