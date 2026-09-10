package com.curso.torrefacao.repository;

import com.curso.torrefacao.domain.ProdutorCafe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutorCafeRepository extends JpaRepository<ProdutorCafe, Long> {

    boolean existsByCnpj(String cnpj);
}
