package br.com.financas.api.dto;

import br.com.financas.domain.entity.TransacaoCartao;
import br.com.financas.domain.enums.Categoria;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoCartaoResponse(
        Long id,
        Long cartaoId,
        String cartaoApelido,
        String descricao,
        BigDecimal valorTotal,
        BigDecimal valorParcela,
        LocalDate dataCompra,
        Integer totalParcelas,
        Categoria categoria,
        String observacao
) {
    public static TransacaoCartaoResponse from(TransacaoCartao t) {
        return new TransacaoCartaoResponse(
                t.getId(),
                t.getCartao().getId(),
                t.getCartao().getApelido(),
                t.getDescricao(),
                t.getValorTotal(),
                t.getValorParcela(),
                t.getDataCompra(),
                t.getTotalParcelas(),
                t.getCategoria(),
                t.getObservacao()
        );
    }
}
