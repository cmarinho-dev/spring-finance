package br.com.financas.service;

import br.com.financas.api.dto.AlertaResponse;
import br.com.financas.domain.entity.Cartao;
import br.com.financas.domain.entity.ContaRecorrente;
import br.com.financas.domain.enums.TipoAlerta;
import br.com.financas.domain.repository.CartaoRepository;
import br.com.financas.domain.repository.ContaRecorrenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Calcula dinamicamente os alertas ativos:
 * - Contas recorrentes a vencer / vencidas no mes corrente
 * - Cartoes proximos do fechamento / fechados
 * - Cartoes proximos do vencimento / vencidos
 * - Alerta de uso alto do limite (>= 80%)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlertaService {

    private final ContaRecorrenteRepository contaRepo;
    private final CartaoRepository cartaoRepo;
    private final PagamentoContaService pagamentoContaService;
    private final FaturaService faturaService;
    private final UsuarioLogadoService usuarioLogadoService;

    public List<AlertaResponse> alertasAtivos() {
        LocalDate hoje = LocalDate.now();
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        List<AlertaResponse> alertas = new ArrayList<>();
        alertas.addAll(alertasContas(hoje, usuarioId));
        alertas.addAll(alertasCartoes(hoje, usuarioId));
        alertas.sort(Comparator.comparing(AlertaResponse::dataReferencia));
        return alertas;
    }

    private List<AlertaResponse> alertasContas(LocalDate hoje, Long usuarioId) {
        List<AlertaResponse> result = new ArrayList<>();
        YearMonth refAtual = YearMonth.from(hoje);
        String refStr = refAtual.toString();

        for (ContaRecorrente c : contaRepo.findByUsuarioIdAndAtivaTrue(usuarioId)) {
            if (c.getDataInicio() != null && hoje.isBefore(c.getDataInicio())) continue;
            if (c.getDataFim() != null && hoje.isAfter(c.getDataFim())) continue;
            if (pagamentoContaService.estaPaga(c.getId(), refStr)) continue;

            int dia = Math.min(c.getDiaVencimento(), refAtual.lengthOfMonth());
            LocalDate vencimento = refAtual.atDay(dia);
            long diasRestantes = ChronoUnit.DAYS.between(hoje, vencimento);

            if (diasRestantes < 0) {
                result.add(new AlertaResponse(
                        TipoAlerta.CONTA_VENCIDA,
                        c.getDescricao() + " esta vencida",
                        "Venceu ha " + Math.abs(diasRestantes) + " dia(s)",
                        vencimento, diasRestantes, c.getValor(), c.getId(), "CRITICO"
                ));
            } else if (diasRestantes <= c.getDiasAlerta()) {
                String severidade = diasRestantes <= 1 ? "CRITICO" : "ATENCAO";
                result.add(new AlertaResponse(
                        TipoAlerta.CONTA_A_VENCER,
                        c.getDescricao() + " vence em " + diasRestantes + " dia(s)",
                        "Vencimento: " + vencimento,
                        vencimento, diasRestantes, c.getValor(), c.getId(), severidade
                ));
            }
        }
        return result;
    }

    private List<AlertaResponse> alertasCartoes(LocalDate hoje, Long usuarioId) {
        List<AlertaResponse> result = new ArrayList<>();
        for (Cartao c : cartaoRepo.findByUsuarioIdAndAtivoTrue(usuarioId)) {
            // ===== Fechamento =====
            int diaFech = Math.min(c.getDiaFechamento(), hoje.lengthOfMonth());
            LocalDate fechMesAtual = LocalDate.of(hoje.getYear(), hoje.getMonth(), diaFech);
            LocalDate proximoFech = hoje.isAfter(fechMesAtual)
                    ? fechMesAtual.plusMonths(1).withDayOfMonth(Math.min(c.getDiaFechamento(),
                            fechMesAtual.plusMonths(1).lengthOfMonth()))
                    : fechMesAtual;
            long diasParaFech = ChronoUnit.DAYS.between(hoje, proximoFech);

            if (diasParaFech == 0) {
                result.add(new AlertaResponse(
                        TipoAlerta.CARTAO_FECHADO,
                        "Cartao " + c.getApelido() + " fecha hoje",
                        "A fatura sera consolidada hoje",
                        proximoFech, 0L, null, c.getId(), "ATENCAO"
                ));
            } else if (diasParaFech <= c.getDiasAlertaFechamento()) {
                result.add(new AlertaResponse(
                        TipoAlerta.CARTAO_FECHANDO,
                        "Cartao " + c.getApelido() + " fecha em " + diasParaFech + " dia(s)",
                        "Fechamento: " + proximoFech,
                        proximoFech, diasParaFech, null, c.getId(), "INFO"
                ));
            }

            // ===== Vencimento =====
            var faturaAtual = faturaService.faturaAtual(c.getId());
            LocalDate venc = faturaAtual.dataVencimento();
            long diasParaVenc = ChronoUnit.DAYS.between(hoje, venc);
            BigDecimal saldo = faturaAtual.saldoEmAberto();

            if (saldo.signum() > 0) {
                if (diasParaVenc < 0) {
                    result.add(new AlertaResponse(
                            TipoAlerta.CARTAO_VENCIDO,
                            "Fatura do " + c.getApelido() + " esta vencida",
                            "Venceu ha " + Math.abs(diasParaVenc) + " dia(s) - saldo " + saldo,
                            venc, diasParaVenc, saldo, c.getId(), "CRITICO"
                    ));
                } else if (diasParaVenc <= c.getDiasAlertaVencimento()) {
                    String sev = diasParaVenc <= 2 ? "CRITICO" : "ATENCAO";
                    result.add(new AlertaResponse(
                            TipoAlerta.CARTAO_A_VENCER,
                            "Fatura do " + c.getApelido() + " vence em " + diasParaVenc + " dia(s)",
                            "Saldo: " + saldo + " - Vencimento: " + venc,
                            venc, diasParaVenc, saldo, c.getId(), sev
                    ));
                }
            }

            // ===== Limite alto =====
            if (c.getLimiteTotal() != null && c.getLimiteTotal().signum() > 0) {
                BigDecimal usado = faturaAtual.valorTotal();
                BigDecimal pct = usado.multiply(BigDecimal.valueOf(100))
                        .divide(c.getLimiteTotal(), 2, java.math.RoundingMode.HALF_UP);
                if (pct.compareTo(BigDecimal.valueOf(80)) >= 0) {
                    result.add(new AlertaResponse(
                            TipoAlerta.LIMITE_CARTAO_ALTO,
                            "Cartao " + c.getApelido() + " com " + pct + "% do limite usado",
                            "Usado: " + usado + " de " + c.getLimiteTotal(),
                            hoje, 0L, usado, c.getId(),
                            pct.compareTo(BigDecimal.valueOf(95)) >= 0 ? "CRITICO" : "ATENCAO"
                    ));
                }
            }
        }
        return result;
    }
}
