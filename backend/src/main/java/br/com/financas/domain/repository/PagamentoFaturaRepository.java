package br.com.financas.domain.repository;

import br.com.financas.domain.entity.PagamentoFatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagamentoFaturaRepository extends JpaRepository<PagamentoFatura, Long> {
    List<PagamentoFatura> findByCartaoIdAndAnoMesReferencia(Long cartaoId, String anoMesReferencia);
    List<PagamentoFatura> findByCartaoId(Long cartaoId);
}
