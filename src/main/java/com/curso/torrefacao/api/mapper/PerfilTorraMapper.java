package com.curso.torrefacao.api.mapper;

import com.curso.torrefacao.api.dto.PerfilTorraResponse;
import com.curso.torrefacao.domain.PerfilTorra;
import org.springframework.stereotype.Component;

@Component
public class PerfilTorraMapper {

    public PerfilTorraResponse toResponse(PerfilTorra perfilTorra) {
        return new PerfilTorraResponse(
                perfilTorra.getId(),
                perfilTorra.getNome(),
                perfilTorra.getStatus());
    }
}
