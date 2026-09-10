package com.curso.torrefacao.application;

import com.curso.torrefacao.domain.ProdutorCafe;
import com.curso.torrefacao.repository.ProdutorCafeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutorCafeService {

    private final ProdutorCafeRepository repository;

    public ProdutorCafeService(ProdutorCafeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProdutorCafe cadastrar(ProdutorCafe produtorCafe) {
        if (repository.existsByCnpj(produtorCafe.getCnpj())) {
            throw new RecursoDuplicadoException("CNPJ já cadastrado");
        }
        return repository.save(produtorCafe);
    }

    @Transactional(readOnly = true)
    public ProdutorCafe buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produtor de café não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<ProdutorCafe> listar() {
        return repository.findAll();
    }
}
