package br.com.financas.domain.repository;

import br.com.financas.domain.entity.PagamentoConta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoContaRepository extends JpaRepository<PagamentoConta, Long> {
    Optional<PagamentoConta> findByContaIdAndAnoMesReferencia(Long contaId, String anoMesReferencia);
    List<PagamentoConta> findByAnoMesReferencia(String anoMesReferencia);
}
