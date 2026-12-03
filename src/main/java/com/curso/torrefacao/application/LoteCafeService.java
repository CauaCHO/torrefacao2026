package com.curso.torrefacao.application;

import com.curso.torrefacao.domain.LoteCafe;
import com.curso.torrefacao.domain.PerfilTorra;
import com.curso.torrefacao.domain.ProdutorCafe;
import com.curso.torrefacao.domain.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.curso.torrefacao.repository.LoteCafeRepository;
import com.curso.torrefacao.repository.PerfilTorraRepository;
import com.curso.torrefacao.repository.ProdutorCafeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoteCafeService {

    private final LoteCafeRepository loteCafeRepository;
    private final PerfilTorraRepository perfilTorraRepository;
    private final ProdutorCafeRepository produtorCafeRepository;

    public LoteCafeService(
            LoteCafeRepository loteCafeRepository,
            PerfilTorraRepository perfilTorraRepository,
            ProdutorCafeRepository produtorCafeRepository) {
        this.loteCafeRepository = loteCafeRepository;
        this.perfilTorraRepository = perfilTorraRepository;
        this.produtorCafeRepository = produtorCafeRepository;
    }

    @Transactional
    public LoteCafe cadastrar(
            LoteCafe loteCafe,
            Long perfilTorraId,
            Long produtorCafeId) {
        if (loteCafeRepository.existsByCodigoLote(loteCafe.getCodigoLote())) {
            throw new RecursoDuplicadoException("Código do lote já cadastrado");
        }

        PerfilTorra perfilTorra = perfilTorraRepository.findById(perfilTorraId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Perfil de torra não encontrado"));
        perfilTorra.adicionarLote(loteCafe);

        if (produtorCafeId != null) {
            ProdutorCafe produtorCafe = produtorCafeRepository.findById(produtorCafeId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Produtor de café não encontrado"));
            loteCafe.associarProdutor(produtorCafe);
        }

        return loteCafeRepository.save(loteCafe);
    }

    @Transactional(readOnly = true)
    public LoteCafe buscarPorId(Long id) {
        return loteCafeRepository.buscarPorIdComRelacionamentos(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Lote de café não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<LoteCafe> listar() {
        return loteCafeRepository.buscarTodosComRelacionamentos();
    }

    @Transactional
    public LoteCafe adicionarPeso(Long id, BigDecimal quantidade) {
        return movimentarPeso(id, quantidade, true);
    }

    @Transactional
    public LoteCafe retirarPeso(Long id, BigDecimal quantidade) {
        return movimentarPeso(id, quantidade, false);
    }

    @Transactional(readOnly = true)
    public Page<LoteCafe> pesquisar(Status status, Long perfilId, Pageable pagina) {
        return loteCafeRepository.pesquisar(status, perfilId, pagina);
    }

    @Transactional
    public LoteCafe atualizar(Long id, String descricao, BigDecimal preco) {
        LoteCafe lote = bloquear(id);
        lote.alterarDescricao(descricao);
        lote.alterarPrecoPorQuilograma(preco);
        return buscarPorId(id);
    }

    @Transactional
    public void inativar(Long id) {
        bloquear(id).inativar();
    }

    private LoteCafe movimentarPeso(Long id, BigDecimal quantidade, boolean entrada) {
        LoteCafe loteCafe = bloquear(id);
        if (entrada) {
            loteCafe.adicionarPeso(quantidade);
        } else {
            loteCafe.retirarPeso(quantidade);
        }
        return buscarPorId(id);
    }

    private LoteCafe bloquear(Long id) {
        return loteCafeRepository.bloquearPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Lote de café não encontrado"));
    }
}
