package br.com.financas.api.controller;

import br.com.financas.api.dto.AlertaResponse;
import br.com.financas.service.AlertaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
@RequiredArgsConstructor
@Tag(name = "Alertas", description = "Alertas de fechamento e vencimento (calculados dinamicamente)")
public class AlertaController {

    private final AlertaService service;

    @GetMapping
    public List<AlertaResponse> ativos() {
        return service.alertasAtivos();
    }
}
