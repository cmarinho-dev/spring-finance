package br.com.financas.api.dto;

import br.com.financas.domain.entity.ContaRecorrente;
import br.com.financas.domain.enums.Categoria;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaRecorrenteResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        Integer diaVencimento,
        Categoria categoria,
        Integer diasAlerta,
        LocalDate dataInicio,
        LocalDate dataFim,
        Boolean ativa,
        String observacao
) {
    public static ContaRecorrenteResponse from(ContaRecorrente c) {
        return new ContaRecorrenteResponse(
                c.getId(), c.getDescricao(), c.getValor(),
                c.getDiaVencimento(), c.getCategoria(), c.getDiasAlerta(),
                c.getDataInicio(), c.getDataFim(), c.getAtiva(), c.getObservacao()
        );
    }
}
