package com.curso.torrefacao.api.dto;

import com.curso.torrefacao.domain.Status;

public record ProdutorCafeResponse(
        Long id,
        String nome,
        String cnpj,
        Status status) {
}
