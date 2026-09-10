package com.curso.torrefacao.api.dto;

import com.curso.torrefacao.domain.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoteCafeResponse(
        Long id,
        String codigoLote,
        String descricao,
        BigDecimal pesoDisponivel,
        BigDecimal precoPorQuilograma,
        BigDecimal pesoMinimo,
        BigDecimal valorDisponivel,
        LocalDate dataTorra,
        Status status,
        Long perfilTorraId,
        String perfilTorraNome,
        Long produtorCafeId,
        String produtorCafeNome) {
}
