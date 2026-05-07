package br.com.financas.api.dto;

import br.com.financas.domain.enums.BandeiraCartao;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CartaoRequest(
        @NotBlank @Size(max = 80) String apelido,
        @Pattern(regexp = "\\d{4}", message = "Devem ser exatamente 4 digitos") String ultimosQuatroDigitos,
        @NotNull BandeiraCartao bandeira,
        @NotNull @DecimalMin(value = "0.00") BigDecimal limiteTotal,
        @NotNull @Min(1) @Max(31) Integer diaFechamento,
        @NotNull @Min(1) @Max(31) Integer diaVencimento,
        @Min(0) @Max(30) Integer diasAlertaFechamento,
        @Min(0) @Max(30) Integer diasAlertaVencimento,
        Boolean ativo
) {}
