package br.com.financas.api.dto;

import br.com.financas.domain.entity.Cartao;
import br.com.financas.domain.enums.BandeiraCartao;

import java.math.BigDecimal;

public record CartaoResponse(
        Long id,
        String apelido,
        String ultimosQuatroDigitos,
        BandeiraCartao bandeira,
        BigDecimal limiteTotal,
        Integer diaFechamento,
        Integer diaVencimento,
        Integer diasAlertaFechamento,
        Integer diasAlertaVencimento,
        Boolean ativo
) {
    public static CartaoResponse from(Cartao c) {
        return new CartaoResponse(
                c.getId(), c.getApelido(), c.getUltimosQuatroDigitos(),
                c.getBandeira(), c.getLimiteTotal(),
                c.getDiaFechamento(), c.getDiaVencimento(),
                c.getDiasAlertaFechamento(), c.getDiasAlertaVencimento(),
                c.getAtivo()
        );
    }
}
