package com.curso.torrefacao.api.mapper;

import com.curso.torrefacao.api.dto.ProdutorCafeRequest;
import com.curso.torrefacao.api.dto.ProdutorCafeResponse;
import com.curso.torrefacao.domain.ProdutorCafe;
import org.springframework.stereotype.Component;

@Component
public class ProdutorCafeMapper {

    public ProdutorCafe toEntity(ProdutorCafeRequest request) {
        return new ProdutorCafe(request.nome(), request.cnpj());
    }

    public ProdutorCafeResponse toResponse(ProdutorCafe produtorCafe) {
        return new ProdutorCafeResponse(
                produtorCafe.getId(),
                produtorCafe.getNome(),
                produtorCafe.getCnpj(),
                produtorCafe.getStatus());
    }
}
