package br.com.financas.api.dto;

import br.com.financas.domain.enums.Categoria;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoCartaoRequest(
        @NotNull Long cartaoId,
        @NotBlank @Size(max = 200) String descricao,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valorTotal,
        @NotNull LocalDate dataCompra,
        @Min(1) @Max(36) Integer totalParcelas,
        @NotNull Categoria categoria,
        @Size(max = 300) String observacao
) {}
