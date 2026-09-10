package com.curso.torrefacao.application;

import com.curso.torrefacao.domain.LoteCafe;
import com.curso.torrefacao.domain.PerfilTorra;
import com.curso.torrefacao.domain.ProdutorCafe;
import com.curso.torrefacao.repository.LoteCafeRepository;
import com.curso.torrefacao.repository.PerfilTorraRepository;
import com.curso.torrefacao.repository.ProdutorCafeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoteCafeServiceTest {

    @Autowired
    private LoteCafeService loteCafeService;

    @Autowired
    private PerfilTorraRepository perfilTorraRepository;

    @Autowired
    private ProdutorCafeRepository produtorCafeRepository;

    @Autowired
    private LoteCafeRepository loteCafeRepository;

    @Test
    void deveCadastrarLoteComPerfilEProdutor() {
        PerfilTorra perfilTorra = perfilTorraRepository.save(
                new PerfilTorra("Torra média de teste"));
        ProdutorCafe produtorCafe = produtorCafeRepository.save(
                new ProdutorCafe("Fazenda de teste", "11111111000191"));

        LoteCafe cadastrado = loteCafeService.cadastrar(
                novoLote("TESTE-SERVICE-001"),
                perfilTorra.getId(),
                produtorCafe.getId());

        assertNotNull(cadastrado.getId());
        assertEquals(perfilTorra.getId(), cadastrado.getPerfilTorra().getId());
        assertEquals(produtorCafe.getId(), cadastrado.getProdutorCafe().getId());
    }

    @Test
    void deveImpedirCodigoDoLoteDuplicado() {
        PerfilTorra perfilTorra = perfilTorraRepository.save(
                new PerfilTorra("Perfil para duplicidade"));
        loteCafeService.cadastrar(
                novoLote("TESTE-DUPLICADO"),
                perfilTorra.getId(),
                null);

        assertThrows(
                RecursoDuplicadoException.class,
                () -> loteCafeService.cadastrar(
                        novoLote("TESTE-DUPLICADO"),
                        perfilTorra.getId(),
                        null));
    }

    @Test
    void deveInformarPerfilInexistenteSemSalvarLote() {
        LoteCafe loteCafe = novoLote("TESTE-SEM-PERFIL");

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> loteCafeService.cadastrar(loteCafe, Long.MAX_VALUE, null));
        assertFalse(loteCafeRepository.existsByCodigoLote("TESTE-SEM-PERFIL"));
    }

    @Test
    void deveAtualizarPesoPorDirtyChecking() {
        PerfilTorra perfilTorra = perfilTorraRepository.save(
                new PerfilTorra("Perfil dirty checking"));
        LoteCafe loteCafe = loteCafeService.cadastrar(
                novoLote("TESTE-DIRTY-CHECKING"),
                perfilTorra.getId(),
                null);

        loteCafeService.adicionarPeso(loteCafe.getId(), new BigDecimal("5.000"));

        LoteCafe atualizado = loteCafeRepository.findById(loteCafe.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("15.000").compareTo(atualizado.getPesoDisponivel()));
    }

    private LoteCafe novoLote(String codigo) {
        return new LoteCafe(
                codigo,
                "Café de teste",
                new BigDecimal("10.000"),
                new BigDecimal("62.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 8, 27));
    }
}
