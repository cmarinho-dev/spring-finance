package br.com.financas.api.controller;

import br.com.financas.api.dto.DashboardResponse;
import br.com.financas.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Visao consolidada do mes: contas, faturas, gastos, alertas e categorias")
public class DashboardController {

    private final DashboardService service;

    /** Resumo mensal. Sem o param "mes" usa o mes atual. Ex: /api/dashboard?mes=2026-05 */
    @GetMapping
    public DashboardResponse resumo(@RequestParam(required = false) String mes) {
        YearMonth ref = (mes != null && !mes.isBlank()) ? YearMonth.parse(mes) : YearMonth.now();
        return service.resumoMensal(ref);
    }
}
