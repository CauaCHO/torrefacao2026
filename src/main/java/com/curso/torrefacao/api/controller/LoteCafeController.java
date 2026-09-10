package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.api.dto.LoteCafeRequest;
import com.curso.torrefacao.api.dto.LoteCafeResponse;
import com.curso.torrefacao.api.mapper.LoteCafeMapper;
import com.curso.torrefacao.application.LoteCafeService;
import com.curso.torrefacao.domain.LoteCafe;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/lotes-cafe")
public class LoteCafeController {

    private final LoteCafeService service;
    private final LoteCafeMapper mapper;

    public LoteCafeController(LoteCafeService service, LoteCafeMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<LoteCafeResponse> cadastrar(
            @Valid @RequestBody LoteCafeRequest request) {
        LoteCafe loteCafe = mapper.toEntity(request);
        LoteCafe cadastrado = service.cadastrar(
                loteCafe,
                request.perfilTorraId(),
                request.produtorCafeId());
        URI location = URI.create("/api/lotes-cafe/" + cadastrado.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(cadastrado));
    }

    @GetMapping("/{id}")
    public LoteCafeResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<LoteCafeResponse> listar() {
        return service.listar().stream().map(mapper::toResponse).toList();
    }
}
