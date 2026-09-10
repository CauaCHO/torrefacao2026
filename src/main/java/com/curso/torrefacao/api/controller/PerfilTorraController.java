package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.api.dto.PerfilTorraRequest;
import com.curso.torrefacao.api.dto.PerfilTorraResponse;
import com.curso.torrefacao.api.mapper.PerfilTorraMapper;
import com.curso.torrefacao.application.PerfilTorraService;
import com.curso.torrefacao.domain.PerfilTorra;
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
@RequestMapping("/api/perfis-torra")
public class PerfilTorraController {

    private final PerfilTorraService service;
    private final PerfilTorraMapper mapper;

    public PerfilTorraController(PerfilTorraService service, PerfilTorraMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PerfilTorraResponse> cadastrar(
            @Valid @RequestBody PerfilTorraRequest request) {
        PerfilTorra perfilTorra = service.cadastrar(request.nome());
        URI location = URI.create("/api/perfis-torra/" + perfilTorra.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(perfilTorra));
    }

    @GetMapping("/{id}")
    public PerfilTorraResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<PerfilTorraResponse> listar() {
        return service.listar().stream().map(mapper::toResponse).toList();
    }
}
