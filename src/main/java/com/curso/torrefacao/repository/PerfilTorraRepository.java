package com.curso.torrefacao.repository;

import com.curso.torrefacao.domain.PerfilTorra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilTorraRepository extends JpaRepository<PerfilTorra, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    Optional<PerfilTorra> findByNomeIgnoreCase(String nome);
}
