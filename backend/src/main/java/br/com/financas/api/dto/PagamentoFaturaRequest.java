package br.com.financas.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagamentoFaturaRequest(
        @NotNull Long cartaoId,
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Formato esperado: YYYY-MM") String anoMesReferencia,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valorPago,
        @NotNull LocalDate dataPagamento,
        @Size(max = 300) String observacao
) {}
