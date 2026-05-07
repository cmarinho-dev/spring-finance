package br.com.financas.api.dto;

import br.com.financas.domain.enums.Categoria;
import br.com.financas.domain.enums.FormaPagamento;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoExcepcionalRequest(
        @NotBlank @Size(max = 200) String descricao,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valor,
        @NotNull LocalDate data,
        @NotNull Categoria categoria,
        @NotNull FormaPagamento formaPagamento,
        @Size(max = 500) String observacao
) {}
