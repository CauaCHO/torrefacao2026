package com.curso.torrefacao.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class VendaConcorrenteTest {
    @Autowired JdbcClient banco;
    @Autowired VendaService vendas;

    @Test
    void duasVendasDisputamUltimosQuilosEApenasUmaConfirma() throws Exception {
        String codigo = "TESTE-" + UUID.randomUUID();
        long perfil = banco.sql("insert into perfil_torra (nome, status) values (:nome, 'ATIVO') returning id")
                .param("nome", codigo).query(Long.class).single();
        long lote = banco.sql("""
                insert into lote_cafe (codigo_lote, descricao, peso_disponivel, preco_por_quilograma,
                  peso_minimo, data_torra, status, perfil_torra_id)
                values (:codigo, 'Teste concorrente', 5, 50, 1, current_date, 'ATIVO', :perfil) returning id
                """).param("codigo", codigo).param("perfil", perfil).query(Long.class).single();
        long cliente = vendas.cadastrarCliente("Cliente teste", codigo + "@example.com");
        var partida = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Boolean> pedido = () -> {
                partida.await();
                try {
                    vendas.registrar(cliente, List.of(new VendaService.ItemSolicitado(lote, new BigDecimal("4"))));
                    return true;
                } catch (IllegalArgumentException e) {
                    return false;
                }
            };
            var primeira = executor.submit(pedido);
            var segunda = executor.submit(pedido);
            partida.countDown();
            int confirmadas = (primeira.get(15, TimeUnit.SECONDS) ? 1 : 0)
                    + (segunda.get(15, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, confirmadas);
            assertEquals(1, banco.sql("select count(*) from venda where cliente_id = :id")
                    .param("id", cliente).query(Integer.class).single());
            assertEquals(0, BigDecimal.ONE.compareTo(banco.sql("select peso_disponivel from lote_cafe where id = :id")
                    .param("id", lote).query(BigDecimal.class).single()));
        } finally {
            banco.sql("delete from item_venda where lote_id = :id").param("id", lote).update();
            banco.sql("delete from venda where cliente_id = :id").param("id", cliente).update();
            banco.sql("delete from cliente where id = :id").param("id", cliente).update();
            banco.sql("delete from lote_cafe where id = :id").param("id", lote).update();
            banco.sql("delete from perfil_torra where id = :id").param("id", perfil).update();
        }
    }
}
