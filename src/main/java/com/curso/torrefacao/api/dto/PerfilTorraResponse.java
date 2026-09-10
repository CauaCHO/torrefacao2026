package com.curso.torrefacao.api.dto;

import com.curso.torrefacao.domain.Status;

public record PerfilTorraResponse(
        Long id,
        String nome,
        Status status) {
}
