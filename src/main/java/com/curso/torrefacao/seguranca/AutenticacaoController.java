package com.curso.torrefacao.seguranca;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AutenticacaoController {
    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AutenticacaoService.Tokens> login(@RequestBody @Valid Login request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(service.login(request.login(), request.senha()));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<AutenticacaoService.Tokens> renovar(@RequestBody @Valid Refresh request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(service.renovar(request.refreshToken()));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> sair(@RequestBody @Valid Refresh request) {
        service.sair(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/operadores")
    public ResponseEntity<Void> operador(@RequestBody @Valid Login request) {
        service.cadastrarOperador(request.login(), request.senha());
        return ResponseEntity.status(201).build();
    }

    @GetMapping("/admin/auditoria")
    public List<AutenticacaoService.Evento> auditoria() {
        return service.auditoria();
    }

    public record Login(@NotBlank @Size(max = 100) String login,
                        @NotBlank @Size(max = 72) String senha) {}
    public record Refresh(@NotBlank @Size(max = 100) String refreshToken) {}
}
