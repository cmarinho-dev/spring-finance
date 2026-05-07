package br.com.financas.domain.repository;

import br.com.financas.domain.entity.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartaoRepository extends JpaRepository<Cartao, Long> {
    List<Cartao> findByUsuarioIdAndAtivoTrue(Long usuarioId);
    List<Cartao> findByUsuarioId(Long usuarioId);
    Optional<Cartao> findByIdAndUsuarioId(Long id, Long usuarioId);
}
