package br.com.financas.api.dto;

import br.com.financas.domain.enums.Categoria;
import br.com.financas.domain.enums.StatusFatura;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Fatura de cartao calculada dinamicamente a partir das transacoes.
 */
public record FaturaResponse(
        Long cartaoId,
        String cartaoApelido,
        String anoMesReferencia,
        LocalDate dataFechamento,
        LocalDate dataVencimento,
        BigDecimal valorTotal,
        BigDecimal valorPago,
        BigDecimal saldoEmAberto,
        StatusFatura status,
        List<ItemFatura> itens
) {
    public record ItemFatura(
            Long transacaoId,
            String descricao,
            LocalDate dataCompra,
            BigDecimal valorParcela,
            Integer parcelaAtual,
            Integer totalParcelas,
            Categoria categoria
    ) {}
}
