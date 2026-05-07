package br.com.financas.api.controller;

import br.com.financas.api.dto.FaturaResponse;
import br.com.financas.api.dto.PagamentoFaturaRequest;
import br.com.financas.domain.entity.PagamentoFatura;
import br.com.financas.service.FaturaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/cartoes/{cartaoId}/faturas")
@RequiredArgsConstructor
@Tag(name = "Faturas", description = "Faturas dos cartoes de credito (calculadas dinamicamente)")
public class FaturaController {

    private final FaturaService faturaService;

    /** Fatura de um mes especifico. Ex: /api/cartoes/1/faturas/2026-05 */
    @GetMapping("/{anoMes}")
    public FaturaResponse fatura(@PathVariable Long cartaoId, @PathVariable String anoMes) {
        return faturaService.calcular(cartaoId, YearMonth.parse(anoMes));
    }

    /** Fatura atual (ainda em aberto ou recem fechada). */
    @GetMapping("/atual")
    public FaturaResponse faturaAtual(@PathVariable Long cartaoId) {
        return faturaService.faturaAtual(cartaoId);
    }

    /** Lista as proximas N faturas (incluindo a atual). */
    @GetMapping("/proximas")
    public List<FaturaResponse> proximas(
            @PathVariable Long cartaoId,
            @RequestParam(defaultValue = "6") int quantidade) {
        return faturaService.listarProximas(cartaoId, quantidade);
    }

    @PostMapping("/pagamentos")
    public ResponseEntity<PagamentoFatura> pagar(
            @PathVariable Long cartaoId,
            @Valid @RequestBody PagamentoFaturaRequest req) {
        if (!cartaoId.equals(req.cartaoId())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(faturaService.registrarPagamento(req));
    }

    @GetMapping("/pagamentos")
    public List<PagamentoFatura> listarPagamentos(@PathVariable Long cartaoId) {
        return faturaService.listarPagamentos(cartaoId);
    }

    @DeleteMapping("/pagamentos/{pagamentoId}")
    public ResponseEntity<Void> deletarPagamento(
            @PathVariable Long cartaoId,
            @PathVariable Long pagamentoId) {
        faturaService.deletarPagamento(pagamentoId);
        return ResponseEntity.noContent().build();
    }
}
