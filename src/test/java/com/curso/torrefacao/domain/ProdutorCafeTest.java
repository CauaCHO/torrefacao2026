package com.curso.torrefacao.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProdutorCafeTest {

    @Test
    void deveCriarProdutorAtivo() {
        ProdutorCafe produtor = new ProdutorCafe(
                "Fazenda Serra Azul",
                "12345678000190");

        assertEquals("Fazenda Serra Azul", produtor.getNome());
        assertEquals("12345678000190", produtor.getCnpj());
        assertEquals(Status.ATIVO, produtor.getStatus());
    }

    @Test
    void deveRejeitarCnpjComFormatoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ProdutorCafe("Fazenda Serra Azul", "12.345"));
    }

    @Test
    void deveRejeitarNomeVazio() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ProdutorCafe(" ", "12345678000190"));
    }

    @Test
    void deveInativarProdutor() {
        ProdutorCafe produtor = new ProdutorCafe(
                "Fazenda Serra Azul",
                "12345678000190");

        produtor.inativar();

        assertEquals(Status.INATIVO, produtor.getStatus());
    }
}
