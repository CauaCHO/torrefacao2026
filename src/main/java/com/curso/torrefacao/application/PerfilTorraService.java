package com.curso.torrefacao.application;

import com.curso.torrefacao.domain.PerfilTorra;
import com.curso.torrefacao.repository.PerfilTorraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilTorraService {

    private final PerfilTorraRepository repository;

    public PerfilTorraService(PerfilTorraRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PerfilTorra cadastrar(String nome) {
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RecursoDuplicadoException("Nome do perfil de torra já cadastrado");
        }
        return repository.save(new PerfilTorra(nome));
    }

    @Transactional(readOnly = true)
    public PerfilTorra buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Perfil de torra não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<PerfilTorra> listar() {
        return repository.findAll();
    }
}
