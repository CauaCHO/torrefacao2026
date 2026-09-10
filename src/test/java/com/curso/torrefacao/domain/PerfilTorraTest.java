package com.curso.torrefacao.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PerfilTorraTest {

    @Test
    void deveAdicionarLoteEManejarOsDoisLadosDaAssociacao() {
        PerfilTorra perfil = new PerfilTorra("Torra média");
        LoteCafe lote = novoLote("LCF-2026-001");

        perfil.adicionarLote(lote);

        assertEquals(1, perfil.getLotes().size());
        assertSame(lote, perfil.getLotes().getFirst());
        assertSame(perfil, lote.getPerfilTorra());
    }

    @Test
    void naoDeveAdicionarLoteNulo() {
        PerfilTorra perfil = new PerfilTorra("Torra média");

        assertThrows(NullPointerException.class, () -> perfil.adicionarLote(null));
    }

    @Test
    void naoDeveAdicionarDoisLotesComOMesmoCodigo() {
        PerfilTorra perfil = new PerfilTorra("Torra média");
        perfil.adicionarLote(novoLote("LCF-2026-001"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> perfil.adicionarLote(novoLote("LCF-2026-001")));

        assertEquals("Código do lote já utilizado no perfil de torra", excecao.getMessage());
    }

    @Test
    void naoDevePermitirQueLotePertencaADoisPerfis() {
        PerfilTorra clara = new PerfilTorra("Torra clara");
        PerfilTorra media = new PerfilTorra("Torra média");
        LoteCafe lote = novoLote("LCF-2026-001");
        clara.adicionarLote(lote);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> media.adicionarLote(lote));

        assertEquals("Lote de café já pertence a outro perfil de torra", excecao.getMessage());
    }

    @Test
    void naoDeveExporUmaListaInternaModificavel() {
        PerfilTorra perfil = new PerfilTorra("Torra média");
        perfil.adicionarLote(novoLote("LCF-2026-001"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> perfil.getLotes().add(novoLote("LCF-2026-002")));
    }

    private LoteCafe novoLote(String codigoLote) {
        return new LoteCafe(
                codigoLote,
                "Café com notas de chocolate",
                new BigDecimal("18.500"),
                new BigDecimal("62.90"),
                LocalDate.of(2026, 8, 15));
    }
}
