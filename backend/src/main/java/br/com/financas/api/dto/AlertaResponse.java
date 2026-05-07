package br.com.financas.api.dto;

import br.com.financas.domain.enums.TipoAlerta;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlertaResponse(
        TipoAlerta tipo,
        String titulo,
        String descricao,
        LocalDate dataReferencia,
        Long diasRestantes,
        BigDecimal valor,
        Long entidadeId,
        String severidade // INFO, ATENCAO, CRITICO
) {}
