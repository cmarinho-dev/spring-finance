package br.com.financas.api.dto;

import br.com.financas.domain.enums.Categoria;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        String anoMesReferencia,
        BigDecimal totalContasRecorrentes,
        BigDecimal totalFaturasCartao,
        BigDecimal totalGastosExcepcionais,
        BigDecimal totalGeral,
        Map<Categoria, BigDecimal> totaisPorCategoria,
        List<AlertaResponse> alertasAtivos,
        List<FaturaResponse> faturasDoMes
) {}
