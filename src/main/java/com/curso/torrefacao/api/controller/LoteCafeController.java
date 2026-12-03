package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.api.dto.LoteCafeRequest;
import com.curso.torrefacao.api.dto.LoteCafeResponse;
import com.curso.torrefacao.api.mapper.LoteCafeMapper;
import com.curso.torrefacao.application.LoteCafeService;
import com.curso.torrefacao.domain.LoteCafe;
import com.curso.torrefacao.domain.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.math.BigDecimal;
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

    @GetMapping("/pesquisa")
    public PaginaLotes pesquisar(@RequestParam(required = false) Status status,
                                 @RequestParam(required = false) Long perfilTorraId,
                                 @RequestParam(defaultValue = "0") int pagina,
                                 @RequestParam(defaultValue = "20") int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 100) {
            throw new IllegalArgumentException("Página deve ser não negativa e tamanho entre 1 e 100");
        }
        var resultado = service.pesquisar(status, perfilTorraId,
                PageRequest.of(pagina, tamanho, Sort.by("id")));
        return new PaginaLotes(resultado.getContent().stream().map(mapper::toResponse).toList(),
                pagina, tamanho, resultado.getTotalElements(), resultado.getTotalPages());
    }

    @PostMapping("/{id}/estoque/entradas")
    public LoteCafeResponse registrarEntrada(@PathVariable Long id, @Valid @RequestBody MovimentoPeso request) {
        return mapper.toResponse(service.adicionarPeso(id, request.quantidade()));
    }

    @PostMapping("/{id}/estoque/saidas")
    public LoteCafeResponse registrarSaida(@PathVariable Long id, @Valid @RequestBody MovimentoPeso request) {
        return mapper.toResponse(service.retirarPeso(id, request.quantidade()));
    }

    @PutMapping("/{id}/dados")
    public LoteCafeResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizacaoLote request) {
        return mapper.toResponse(service.atualizar(id, request.descricao(), request.precoPorQuilograma()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        service.inativar(id);
        return ResponseEntity.noContent().build();
    }

    public record AtualizacaoLote(
            @NotBlank @Size(max = 150) String descricao,
            @NotNull @PositiveOrZero @Digits(integer = 16, fraction = 2) BigDecimal precoPorQuilograma) {}

    public record MovimentoPeso(@NotNull @Positive @Digits(integer = 15, fraction = 3) BigDecimal quantidade) {}

    public record PaginaLotes(List<LoteCafeResponse> itens, int pagina, int tamanho,
                              long totalElementos, int totalPaginas) {}
}
