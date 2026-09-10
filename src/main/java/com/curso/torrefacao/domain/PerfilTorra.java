package com.curso.torrefacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "perfil_torra")
public class PerfilTorra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @OneToMany(mappedBy = "perfilTorra", fetch = FetchType.LAZY)
    private List<LoteCafe> lotes = new ArrayList<>();

    protected PerfilTorra() {
    }

    public PerfilTorra(String nome) {
        this.nome = validarTextoObrigatorio(nome, "Nome do perfil de torra é obrigatório");
        this.status = Status.ATIVO;
    }

    public void adicionarLote(LoteCafe loteCafe) {
        Objects.requireNonNull(loteCafe, "Lote de café é obrigatório");

        boolean codigoJaUtilizado = lotes.stream()
                .anyMatch(item -> item != loteCafe
                        && item.getCodigoLote().equals(loteCafe.getCodigoLote()));

        if (codigoJaUtilizado) {
            throw new IllegalArgumentException("Código do lote já utilizado no perfil de torra");
        }

        loteCafe.associarAo(this);

        if (!lotes.contains(loteCafe)) {
            lotes.add(loteCafe);
        }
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

    public Status getStatus() {
        return status;
    }

    public List<LoteCafe> getLotes() {
        return List.copyOf(lotes);
    }

    private static String validarTextoObrigatorio(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }
}
