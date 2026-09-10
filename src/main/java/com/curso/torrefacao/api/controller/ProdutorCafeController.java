package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.api.dto.ProdutorCafeRequest;
import com.curso.torrefacao.api.dto.ProdutorCafeResponse;
import com.curso.torrefacao.api.mapper.ProdutorCafeMapper;
import com.curso.torrefacao.application.ProdutorCafeService;
import com.curso.torrefacao.domain.ProdutorCafe;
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
@RequestMapping("/api/produtores-cafe")
public class ProdutorCafeController {

    private final ProdutorCafeService service;
    private final ProdutorCafeMapper mapper;

    public ProdutorCafeController(ProdutorCafeService service, ProdutorCafeMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<ProdutorCafeResponse> cadastrar(
            @Valid @RequestBody ProdutorCafeRequest request) {
        ProdutorCafe produtorCafe = service.cadastrar(mapper.toEntity(request));
        URI location = URI.create("/api/produtores-cafe/" + produtorCafe.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(produtorCafe));
    }

    @GetMapping("/{id}")
    public ProdutorCafeResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<ProdutorCafeResponse> listar() {
        return service.listar().stream().map(mapper::toResponse).toList();
    }
}
