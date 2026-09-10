package com.curso.torrefacao.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LoteCafeRequest(
        @NotBlank(message = "Código do lote é obrigatório")
        @Size(max = 50, message = "Código do lote deve possuir no máximo 50 caracteres")
        String codigoLote,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(max = 150, message = "Descrição deve possuir no máximo 150 caracteres")
        String descricao,

        @NotNull(message = "Peso disponível é obrigatório")
        @PositiveOrZero(message = "Peso disponível não pode ser negativo")
        BigDecimal pesoDisponivel,

        @NotNull(message = "Preço por quilograma é obrigatório")
        @PositiveOrZero(message = "Preço por quilograma não pode ser negativo")
        BigDecimal precoPorQuilograma,

        @NotNull(message = "Peso mínimo é obrigatório")
        @PositiveOrZero(message = "Peso mínimo não pode ser negativo")
        BigDecimal pesoMinimo,

        @NotNull(message = "Perfil de torra é obrigatório")
        @Positive(message = "Identificador do perfil de torra deve ser positivo")
        Long perfilTorraId,

        @Positive(message = "Identificador do produtor de café deve ser positivo")
        Long produtorCafeId) {
}
