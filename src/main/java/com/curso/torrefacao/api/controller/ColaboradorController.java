package com.curso.torrefacao.api.controller;

import com.curso.torrefacao.application.RecursoNaoEncontradoException;
import com.curso.torrefacao.domain.Cpf;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/colaboradores")
public class ColaboradorController {
    private final JdbcClient banco;

    public ColaboradorController(JdbcClient banco) {
        this.banco = banco;
    }

    @PostMapping
    public ResponseEntity<Resumo> cadastrar(@Valid @RequestBody Cadastro cadastro) {
        var nome = cadastro.nome().strip();
        var cpf = Cpf.normalizar(cadastro.cpf());
        long id = banco.sql("insert into colaborador (nome, cpf) values (:nome, :cpf) returning id")
                .param("nome", nome).param("cpf", cpf).query(Long.class).single();
        return ResponseEntity.created(URI.create("/api/colaboradores/" + id)).body(new Resumo(id, nome));
    }

    @GetMapping("/{id}")
    public Resumo consultar(@PathVariable long id) {
        return banco.sql("select id, nome from colaborador where id = :id").param("id", id)
                .query((linha, numero) -> new Resumo(linha.getLong("id"), linha.getString("nome")))
                .optional().orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado"));
    }

    public record Cadastro(@NotBlank @Size(max = 120) String nome, @NotBlank @Size(max = 14) String cpf) {}
    public record Resumo(long id, String nome) {}
}
