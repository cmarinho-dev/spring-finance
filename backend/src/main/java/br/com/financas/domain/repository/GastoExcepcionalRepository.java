package br.com.financas.domain.repository;

import br.com.financas.domain.entity.GastoExcepcional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GastoExcepcionalRepository extends JpaRepository<GastoExcepcional, Long> {
    List<GastoExcepcional> findByUsuarioIdAndDataBetweenOrderByDataDesc(Long usuarioId, LocalDate inicio, LocalDate fim);
    List<GastoExcepcional> findByUsuarioIdOrderByDataDesc(Long usuarioId);
    Optional<GastoExcepcional> findByIdAndUsuarioId(Long id, Long usuarioId);
}
