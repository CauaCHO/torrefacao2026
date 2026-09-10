package com.curso.torrefacao.api.mapper;

import com.curso.torrefacao.api.dto.LoteCafeRequest;
import com.curso.torrefacao.api.dto.LoteCafeResponse;
import com.curso.torrefacao.domain.LoteCafe;
import com.curso.torrefacao.domain.ProdutorCafe;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class LoteCafeMapper {

    public LoteCafe toEntity(LoteCafeRequest request) {
        return new LoteCafe(
                request.codigoLote(),
                request.descricao(),
                request.pesoDisponivel(),
                request.precoPorQuilograma(),
                request.pesoMinimo(),
                LocalDate.now());
    }

    public LoteCafeResponse toResponse(LoteCafe loteCafe) {
        ProdutorCafe produtorCafe = loteCafe.getProdutorCafe();

        return new LoteCafeResponse(
                loteCafe.getId(),
                loteCafe.getCodigoLote(),
                loteCafe.getDescricao(),
                loteCafe.getPesoDisponivel(),
                loteCafe.getPrecoPorQuilograma(),
                loteCafe.getPesoMinimo(),
                loteCafe.calcularValorDisponivel(),
                loteCafe.getDataTorra(),
                loteCafe.getStatus(),
                loteCafe.getPerfilTorra().getId(),
                loteCafe.getPerfilTorra().getNome(),
                produtorCafe == null ? null : produtorCafe.getId(),
                produtorCafe == null ? null : produtorCafe.getNome());
    }
}
