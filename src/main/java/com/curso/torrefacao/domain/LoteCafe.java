package com.curso.torrefacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(
        name = "lote_cafe",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_lote_cafe_codigo_lote",
                columnNames = "codigo_lote"))
public class LoteCafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_lote", nullable = false, length = 50)
    private String codigoLote;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(name = "peso_disponivel", nullable = false, precision = 18, scale = 3)
    private BigDecimal pesoDisponivel;

    @Column(name = "preco_por_quilograma", nullable = false, precision = 18, scale = 2)
    private BigDecimal precoPorQuilograma;

    @Column(name = "peso_minimo", nullable = false, precision = 18, scale = 3)
    private BigDecimal pesoMinimo;

    @Column(name = "data_torra", nullable = false)
    private LocalDate dataTorra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "perfil_torra_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_lote_cafe_perfil_torra"))
    private PerfilTorra perfilTorra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "produtor_cafe_id",
            foreignKey = @ForeignKey(name = "fk_lote_cafe_produtor_cafe"))
    private ProdutorCafe produtorCafe;

    protected LoteCafe() {
    }

    public LoteCafe(
            String codigoLote,
            String descricao,
            BigDecimal pesoDisponivel,
            BigDecimal precoPorQuilograma,
            LocalDate dataTorra) {
        this(
                codigoLote,
                descricao,
                pesoDisponivel,
                precoPorQuilograma,
                BigDecimal.ZERO,
                dataTorra);
    }

    public LoteCafe(
            String codigoLote,
            String descricao,
            BigDecimal pesoDisponivel,
            BigDecimal precoPorQuilograma,
            BigDecimal pesoMinimo,
            LocalDate dataTorra) {
        this.codigoLote = validarTextoObrigatorio(
                codigoLote,
                "Código do lote é obrigatório");
        this.descricao = validarTextoObrigatorio(
                descricao,
                "Descrição é obrigatória");
        this.pesoDisponivel = validarNaoNegativo(
                pesoDisponivel,
                "Peso disponível não pode ser negativo");
        this.precoPorQuilograma = validarNaoNegativo(
                precoPorQuilograma,
                "Preço por quilograma não pode ser negativo");
        this.pesoMinimo = validarNaoNegativo(
                pesoMinimo,
                "Peso mínimo não pode ser negativo");
        this.dataTorra = Objects.requireNonNull(
                dataTorra,
                "Data da torra é obrigatória");
        this.status = Status.ATIVO;
    }

    public BigDecimal calcularValorDisponivel() {
        return pesoDisponivel
                .multiply(precoPorQuilograma)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void adicionarPeso(BigDecimal quantidade) {
        validarPositivo(quantidade, "Peso adicionado deve ser maior que zero");
        this.pesoDisponivel = pesoDisponivel.add(quantidade);
    }

    public void retirarPeso(BigDecimal quantidade) {
        validarPositivo(quantidade, "Peso retirado deve ser maior que zero");

        if (pesoDisponivel.compareTo(quantidade) < 0) {
            throw new IllegalArgumentException("Peso disponível insuficiente");
        }

        this.pesoDisponivel = pesoDisponivel.subtract(quantidade);
    }

    public void alterarDescricao(String novaDescricao) {
        this.descricao = validarTextoObrigatorio(
                novaDescricao,
                "Descrição é obrigatória");
    }

    public void alterarPrecoPorQuilograma(BigDecimal novoPreco) {
        this.precoPorQuilograma = validarNaoNegativo(
                novoPreco,
                "Preço por quilograma não pode ser negativo");
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    void associarAo(PerfilTorra perfilTorra) {
        Objects.requireNonNull(perfilTorra, "Perfil de torra é obrigatório");

        if (this.perfilTorra != null && this.perfilTorra != perfilTorra) {
            throw new IllegalStateException("Lote de café já pertence a outro perfil de torra");
        }

        this.perfilTorra = perfilTorra;
    }

    public void associarProdutor(ProdutorCafe produtorCafe) {
        this.produtorCafe = Objects.requireNonNull(
                produtorCafe,
                "Produtor de café é obrigatório");
    }

    public Long getId() {
        return id;
    }

    public String getCodigoLote() {
        return codigoLote;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPesoDisponivel() {
        return pesoDisponivel;
    }

    public BigDecimal getPrecoPorQuilograma() {
        return precoPorQuilograma;
    }

    public BigDecimal getPesoMinimo() {
        return pesoMinimo;
    }

    public LocalDate getDataTorra() {
        return dataTorra;
    }

    public Status getStatus() {
        return status;
    }

    public PerfilTorra getPerfilTorra() {
        return perfilTorra;
    }

    public ProdutorCafe getProdutorCafe() {
        return produtorCafe;
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }

    private static BigDecimal validarNaoNegativo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    private static void validarPositivo(BigDecimal valor, String mensagem) {
        Objects.requireNonNull(valor, mensagem);
        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
