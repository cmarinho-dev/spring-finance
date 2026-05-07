package br.com.financas.domain.repository;

import br.com.financas.domain.entity.ContaRecorrente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContaRecorrenteRepository extends JpaRepository<ContaRecorrente, Long> {
    List<ContaRecorrente> findByUsuarioIdAndAtivaTrue(Long usuarioId);
    List<ContaRecorrente> findByUsuarioId(Long usuarioId);
    Optional<ContaRecorrente> findByIdAndUsuarioId(Long id, Long usuarioId);
}
