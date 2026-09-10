package com.curso.torrefacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "produtor_cafe",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_produtor_cafe_cnpj",
                columnNames = "cnpj"))
public class ProdutorCafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected ProdutorCafe() {
    }

    public ProdutorCafe(String nome, String cnpj) {
        this.nome = validarTextoObrigatorio(
                nome,
                "Nome do produtor de café é obrigatório");
        this.cnpj = validarCnpj(cnpj);
        this.status = Status.ATIVO;
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public Status getStatus() {
        return status;
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }

    private static String validarCnpj(String cnpj) {
        String valor = validarTextoObrigatorio(cnpj, "CNPJ é obrigatório");
        if (!valor.matches("\\d{14}")) {
            throw new IllegalArgumentException("CNPJ deve possuir 14 dígitos");
        }
        return valor;
    }
}
