package br.com.financas.api.dto;

import br.com.financas.domain.enums.Categoria;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaRecorrenteRequest(
        @NotBlank @Size(max = 120) String descricao,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valor,
        @NotNull @Min(1) @Max(31) Integer diaVencimento,
        @NotNull Categoria categoria,
        @Min(0) @Max(30) Integer diasAlerta,
        @NotNull LocalDate dataInicio,
        LocalDate dataFim,
        Boolean ativa,
        @Size(max = 500) String observacao
) {}
