package com.curso.torrefacao.application;

import com.curso.torrefacao.domain.Status;
import com.curso.torrefacao.repository.LoteCafeRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

@Service
public class VendaService {
    private final JdbcClient banco;
    private final LoteCafeRepository lotes;

    public VendaService(JdbcClient banco, LoteCafeRepository lotes) {
        this.banco = banco;
        this.lotes = lotes;
    }

    @Transactional
    public long cadastrarCliente(String nome, String email) {
        return banco.sql("insert into cliente (nome, email) values (:nome, :email) returning id")
                .param("nome", nome.strip()).param("email", email.strip().toLowerCase(Locale.ROOT))
                .query(Long.class).single();
    }

    @Transactional
    public long registrar(long clienteId, List<ItemSolicitado> itens) {
        return registrar(clienteId, null, itens);
    }

    @Transactional
    public long registrar(long clienteId, Long colaboradorId, List<ItemSolicitado> itens) {
        banco.sql("select id from cliente where id = :id").param("id", clienteId)
                .query(Long.class).optional()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));

        var quantidades = new TreeMap<Long, BigDecimal>();
        for (var item : itens) {
            if (quantidades.putIfAbsent(item.loteId(), item.quantidade()) != null) {
                throw new IllegalArgumentException("O lote não pode se repetir na venda");
            }
        }

        if (colaboradorId != null) {
            banco.sql("select id from colaborador where id = :id").param("id", colaboradorId)
                    .query(Long.class).optional()
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado"));
        }
        long vendaId = banco.sql("""
                insert into venda (cliente_id, colaborador_id) values (:id, :colaborador) returning id
                """).param("id", clienteId).param("colaborador", colaboradorId, java.sql.Types.BIGINT)
                .query(Long.class).single();

        // Todos os pedidos adquirem bloqueios na mesma ordem.
        for (var item : quantidades.entrySet()) {
            var lote = lotes.bloquearPorId(item.getKey())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Lote de café não encontrado"));
            if (lote.getStatus() != Status.ATIVO || item.getValue().compareTo(lote.getPesoMinimo()) < 0) {
                throw new IllegalArgumentException("Lote inativo ou quantidade abaixo do mínimo");
            }
            lote.retirarPeso(item.getValue());
            banco.sql("""
                    insert into item_venda (venda_id, lote_id, quantidade, preco_por_quilograma)
                    values (:venda, :lote, :quantidade, :preco)
                    """)
                    .param("venda", vendaId).param("lote", item.getKey())
                    .param("quantidade", item.getValue()).param("preco", lote.getPrecoPorQuilograma())
                    .update();
        }
        return vendaId;
    }

    @Transactional(readOnly = true)
    public ClienteResumo consultarCliente(long id) {
        return banco.sql("select id, nome, email from cliente where id = :id")
                .param("id", id)
                .query((linha, numero) -> new ClienteResumo(linha.getLong("id"),
                        linha.getString("nome"), linha.getString("email")))
                .optional().orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    @Transactional(readOnly = true)
    public VendaResumo consultar(long id) {
        var vinculos = banco.sql("select cliente_id, colaborador_id from venda where id = :id").param("id", id)
                .query((linha, numero) -> new Vinculos(linha.getLong("cliente_id"),
                        linha.getObject("colaborador_id", Long.class))).optional()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada"));
        var itens = banco.sql("""
                select lote_id, quantidade, preco_por_quilograma
                from item_venda where venda_id = :id order by lote_id
                """).param("id", id)
                .query((linha, numero) -> new ItemRegistrado(linha.getLong("lote_id"),
                        linha.getBigDecimal("quantidade"), linha.getBigDecimal("preco_por_quilograma")))
                .list();
        return new VendaResumo(id, vinculos.clienteId(), vinculos.colaboradorId(), itens);
    }

    public record ItemSolicitado(long loteId, BigDecimal quantidade) {}
    public record ClienteResumo(long id, String nome, String email) {}
    public record ItemRegistrado(long loteId, BigDecimal quantidade, BigDecimal precoPorQuilograma) {}
    private record Vinculos(long clienteId, Long colaboradorId) {}
    public record VendaResumo(long id, long clienteId, Long colaboradorId, List<ItemRegistrado> itens) {}
}
