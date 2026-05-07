package br.com.financas.domain.repository;

import br.com.financas.domain.entity.TransacaoCartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransacaoCartaoRepository extends JpaRepository<TransacaoCartao, Long> {

    List<TransacaoCartao> findByCartaoId(Long cartaoId);

    List<TransacaoCartao> findByCartaoIdAndDataCompraBetween(Long cartaoId, LocalDate inicio, LocalDate fim);

    /**
     * Para faturas: como uma compra parcelada cai em varias faturas,
     * buscamos todas as transacoes do cartao cuja data de compra eh <= fimPeriodo
     * e que ainda tenham parcelas pendentes apos inicioPeriodo.
     * O calculo final eh feito no FaturaService.
     */
    List<TransacaoCartao> findByCartaoIdAndDataCompraLessThanEqual(Long cartaoId, LocalDate dataLimite);
}
