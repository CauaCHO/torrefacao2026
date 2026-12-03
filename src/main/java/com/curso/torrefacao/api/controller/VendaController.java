package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.application.VendaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class VendaController {
    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @PostMapping("/clientes")
    public ResponseEntity<Identificador> cadastrarCliente(@Valid @RequestBody ClienteRequest request) {
        long id = service.cadastrarCliente(request.nome(), request.email());
        return ResponseEntity.created(URI.create("/api/clientes/" + id)).body(new Identificador(id));
    }

    @GetMapping("/clientes/{id}")
    public VendaService.ClienteResumo consultarCliente(@PathVariable long id) {
        return service.consultarCliente(id);
    }

    @PostMapping("/vendas")
    public ResponseEntity<VendaService.VendaResumo> vender(@Valid @RequestBody VendaRequest request) {
        var itens = request.itens().stream()
                .map(item -> new VendaService.ItemSolicitado(item.loteId(), item.quantidade())).toList();
        long id = service.registrar(request.clienteId(), request.colaboradorId(), itens);
        return ResponseEntity.created(URI.create("/api/vendas/" + id)).body(service.consultar(id));
    }

    @GetMapping("/vendas/{id}")
    public VendaService.VendaResumo consultar(@PathVariable long id) {
        return service.consultar(id);
    }

    public record ClienteRequest(@NotBlank @Size(max = 120) String nome,
                                 @NotBlank @Email @Size(max = 160) String email) {}
    public record Identificador(long id) {}
    public record VendaRequest(@NotNull @Positive Long clienteId, @Positive Long colaboradorId,
                               @NotEmpty @Size(max = 100) List<@NotNull @Valid ItemRequest> itens) {}
    public record ItemRequest(@NotNull @Positive Long loteId,
                              @NotNull @Positive @Digits(integer = 15, fraction = 3) BigDecimal quantidade) {}
}
