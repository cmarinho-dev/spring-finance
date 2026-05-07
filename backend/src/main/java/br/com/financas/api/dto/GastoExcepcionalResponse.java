package br.com.financas.api.dto;

import br.com.financas.domain.entity.GastoExcepcional;
import br.com.financas.domain.enums.Categoria;
import br.com.financas.domain.enums.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoExcepcionalResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        Categoria categoria,
        FormaPagamento formaPagamento,
        String observacao
) {
    public static GastoExcepcionalResponse from(GastoExcepcional g) {
        return new GastoExcepcionalResponse(
                g.getId(), g.getDescricao(), g.getValor(),
                g.getData(), g.getCategoria(), g.getFormaPagamento(), g.getObservacao()
        );
    }
}
