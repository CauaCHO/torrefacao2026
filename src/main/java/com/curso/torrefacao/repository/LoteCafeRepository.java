package com.curso.torrefacao.repository;

import com.curso.torrefacao.domain.LoteCafe;
import com.curso.torrefacao.domain.Status;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoteCafeRepository extends JpaRepository<LoteCafe, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoteCafe l where l.id = :id")
    Optional<LoteCafe> bloquearPorId(@Param("id") Long id);

    @EntityGraph(attributePaths = {"perfilTorra", "produtorCafe"})
    @Query("""
            select l from LoteCafe l
            where (:status is null or l.status = :status)
              and (:perfilId is null or l.perfilTorra.id = :perfilId)
            """)
    Page<LoteCafe> pesquisar(@Param("status") Status status,
                            @Param("perfilId") Long perfilId, Pageable pagina);

    Optional<LoteCafe> findByCodigoLote(String codigoLote);

    boolean existsByCodigoLote(String codigoLote);

    List<LoteCafe> findByPerfilTorraId(Long perfilTorraId);

    List<LoteCafe> findByStatus(Status status);

    @EntityGraph(attributePaths = {"perfilTorra", "produtorCafe"})
    @Query("select l from LoteCafe l order by l.id")
    List<LoteCafe> buscarTodosComRelacionamentos();

    @EntityGraph(attributePaths = {"perfilTorra", "produtorCafe"})
    @Query("select l from LoteCafe l where l.id = :id")
    Optional<LoteCafe> buscarPorIdComRelacionamentos(@Param("id") Long id);
}
