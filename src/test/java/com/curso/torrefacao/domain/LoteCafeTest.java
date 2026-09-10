package com.curso.torrefacao.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoteCafeTest {

    @Test
    void deveCriarLoteAtivoComDadosValidos() {
        LoteCafe lote = novoLote("18.500", "62.90");

        assertEquals("LCF-2026-001", lote.getCodigoLote());
        assertEquals("Mantiqueira Doce", lote.getDescricao());
        assertEquals(Status.ATIVO, lote.getStatus());
        assertEquals(LocalDate.of(2026, 8, 15), lote.getDataTorra());
    }

    @Test
    void deveCalcularValorDisponivel() {
        LoteCafe lote = novoLote("18.500", "62.90");

        BigDecimal valorDisponivel = lote.calcularValorDisponivel();

        assertEquals(0, new BigDecimal("1163.65").compareTo(valorDisponivel));
    }

    @Test
    void deveAdicionarERetirarPeso() {
        LoteCafe lote = novoLote("18.500", "62.90");

        lote.adicionarPeso(new BigDecimal("2.500"));
        lote.retirarPeso(new BigDecimal("1.000"));

        assertEquals(0, new BigDecimal("20.000").compareTo(lote.getPesoDisponivel()));
    }

    @Test
    void naoDeveRetirarPesoMaiorQueODisponivel() {
        LoteCafe lote = novoLote("18.500", "62.90");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> lote.retirarPeso(new BigDecimal("18.501")));

        assertEquals("Peso disponível insuficiente", excecao.getMessage());
    }

    @Test
    void naoDeveCriarLoteComCodigoEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LoteCafe(
                        "  ",
                        "Mantiqueira Doce",
                        BigDecimal.ZERO,
                        new BigDecimal("62.90"),
                        LocalDate.of(2026, 8, 15)));
    }

    @Test
    void naoDeveCriarLoteComPesoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> novoLote("-0.001", "62.90"));
    }

    @Test
    void deveAlterarOStatusPorComportamentoExplicito() {
        LoteCafe lote = novoLote("18.500", "62.90");

        lote.inativar();
        assertEquals(Status.INATIVO, lote.getStatus());

        lote.ativar();
        assertEquals(Status.ATIVO, lote.getStatus());
    }

    private LoteCafe novoLote(String pesoDisponivel, String precoPorQuilograma) {
        return new LoteCafe(
                "LCF-2026-001",
                "Mantiqueira Doce",
                new BigDecimal(pesoDisponivel),
                new BigDecimal(precoPorQuilograma),
                LocalDate.of(2026, 8, 15));
    }
}
