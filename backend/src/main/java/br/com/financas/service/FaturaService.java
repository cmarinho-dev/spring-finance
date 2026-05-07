package br.com.financas.service;

import br.com.financas.api.dto.FaturaResponse;
import br.com.financas.api.dto.FaturaResponse.ItemFatura;
import br.com.financas.api.dto.PagamentoFaturaRequest;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.Cartao;
import br.com.financas.domain.entity.PagamentoFatura;
import br.com.financas.domain.entity.TransacaoCartao;
import br.com.financas.domain.enums.StatusFatura;
import br.com.financas.domain.repository.PagamentoFaturaRepository;
import br.com.financas.domain.repository.TransacaoCartaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Calcula a fatura de um cartao em uma referencia mes/ano.
 *
 * REGRAS:
 * - O ciclo da fatura de referencia YYYY-MM eh:
 *     fechamento = (mes anterior, dia diaFechamento do cartao) + 1 dia
 *     fechamento_atual = (mes da referencia, dia diaFechamento do cartao)
 *   Tudo que foi comprado entre fechamentoAnterior + 1d e fechamentoAtual entra na fatura.
 *   Por convencao: a "data de fechamento" da fatura YYYY-MM eh o diaFechamento do mes YYYY-MM.
 *   Vencimento eh o diaVencimento do mes YYYY-MM (ou do mes seguinte se vencimento < fechamento).
 *
 * - Compras parceladas entram em N faturas consecutivas, comecando na fatura cuja janela
 *   contem a dataCompra. Cada fatura recebe 1/N do valorTotal.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FaturaService {

    private final TransacaoCartaoRepository transacaoRepo;
    private final PagamentoFaturaRepository pagamentoRepo;
    private final CartaoService cartaoService;

    public FaturaResponse calcular(Long cartaoId, YearMonth referencia) {
        Cartao cartao = cartaoService.buscarEntidade(cartaoId);
        return montarFatura(cartao, referencia);
    }

    /** Lista as faturas (referencia atual + N proximas) para um cartao. */
    public List<FaturaResponse> listarProximas(Long cartaoId, int quantidade) {
        Cartao cartao = cartaoService.buscarEntidade(cartaoId);
        YearMonth atual = referenciaAtual(cartao, LocalDate.now());
        List<FaturaResponse> faturas = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            faturas.add(montarFatura(cartao, atual.plusMonths(i)));
        }
        return faturas;
    }

    public FaturaResponse faturaAtual(Long cartaoId) {
        Cartao cartao = cartaoService.buscarEntidade(cartaoId);
        return montarFatura(cartao, referenciaAtual(cartao, LocalDate.now()));
    }

    /**
     * Determina qual eh a referencia "atual" da fatura para a data informada.
     * Se hoje <= dia de fechamento do mes corrente, a fatura corrente eh a do mes corrente.
     * Senao, a corrente eh a do proximo mes.
     */
    public YearMonth referenciaAtual(Cartao cartao, LocalDate hoje) {
        int diaFech = Math.min(cartao.getDiaFechamento(), hoje.lengthOfMonth());
        LocalDate fechMesAtual = LocalDate.of(hoje.getYear(), hoje.getMonth(), diaFech);
        if (!hoje.isAfter(fechMesAtual)) {
            return YearMonth.from(hoje);
        }
        return YearMonth.from(hoje).plusMonths(1);
    }

    @Transactional
    public PagamentoFatura registrarPagamento(PagamentoFaturaRequest req) {
        Cartao cartao = cartaoService.buscarEntidade(req.cartaoId());
        // valida formato YearMonth
        YearMonth.parse(req.anoMesReferencia());
        var pag = PagamentoFatura.builder()
                .cartao(cartao)
                .anoMesReferencia(req.anoMesReferencia())
                .valorPago(req.valorPago())
                .dataPagamento(req.dataPagamento())
                .observacao(req.observacao())
                .build();
        return pagamentoRepo.save(pag);
    }

    @Transactional
    public void deletarPagamento(Long pagamentoId) {
        var p = pagamentoRepo.findById(pagamentoId)
                .orElseThrow(() -> ResourceNotFoundException.of("Pagamento de fatura", pagamentoId));
        pagamentoRepo.delete(p);
    }

    public List<PagamentoFatura> listarPagamentos(Long cartaoId) {
        return pagamentoRepo.findByCartaoId(cartaoId);
    }

    // ===================== INTERNO =====================

    private FaturaResponse montarFatura(Cartao cartao, YearMonth referencia) {
        // Janela da fatura
        LocalDate fechamentoAtual = ajustarDia(referencia, cartao.getDiaFechamento());
        LocalDate fechamentoAnterior = ajustarDia(referencia.minusMonths(1), cartao.getDiaFechamento());
        LocalDate inicioJanela = fechamentoAnterior.plusDays(1);

        // Vencimento: se diaVencimento < diaFechamento, vence no proximo mes
        LocalDate vencimento;
        if (cartao.getDiaVencimento() <= cartao.getDiaFechamento()) {
            vencimento = ajustarDia(referencia.plusMonths(1), cartao.getDiaVencimento());
        } else {
            vencimento = ajustarDia(referencia, cartao.getDiaVencimento());
        }

        // Buscar todas as transacoes do cartao com data <= fechamentoAtual.
        // Filtrar parcelas que caem nesta janela.
        List<TransacaoCartao> transacoes = transacaoRepo
                .findByCartaoIdAndDataCompraLessThanEqual(cartao.getId(), fechamentoAtual);

        List<ItemFatura> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (TransacaoCartao t : transacoes) {
            // Determina em qual fatura a 1a parcela cai
            YearMonth refPrimeiraParcela = referenciaDaCompra(cartao, t.getDataCompra());
            // Diferenca em meses entre refPrimeiraParcela e referencia atual
            long offset = ChronoUnit.MONTHS.between(refPrimeiraParcela, referencia);
            int parcelaAtual = (int) offset + 1;
            if (parcelaAtual < 1 || parcelaAtual > t.getTotalParcelas()) {
                continue;
            }
            BigDecimal valorParcela = t.getValorParcela();
            total = total.add(valorParcela);
            itens.add(new ItemFatura(
                    t.getId(),
                    t.getDescricao(),
                    t.getDataCompra(),
                    valorParcela,
                    parcelaAtual,
                    t.getTotalParcelas(),
                    t.getCategoria()
            ));
        }

        // Pagamentos registrados para esta referencia
        BigDecimal pago = pagamentoRepo
                .findByCartaoIdAndAnoMesReferencia(cartao.getId(), referencia.toString())
                .stream()
                .map(PagamentoFatura::getValorPago)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldo = total.subtract(pago);
        if (saldo.signum() < 0) saldo = BigDecimal.ZERO;

        StatusFatura status = calcularStatus(LocalDate.now(), fechamentoAtual, vencimento, total, pago);

        return new FaturaResponse(
                cartao.getId(),
                cartao.getApelido(),
                referencia.toString(),
                fechamentoAtual,
                vencimento,
                total,
                pago,
                saldo,
                status,
                itens
        );
    }

    private StatusFatura calcularStatus(LocalDate hoje, LocalDate fechamento, LocalDate vencimento,
                                        BigDecimal total, BigDecimal pago) {
        if (total.signum() > 0 && pago.compareTo(total) >= 0) return StatusFatura.PAGA;
        if (hoje.isAfter(vencimento)) return StatusFatura.VENCIDA;
        if (!hoje.isAfter(fechamento)) return StatusFatura.ABERTA;
        return StatusFatura.FECHADA;
    }

    /** Em qual fatura (ano-mes) cai a primeira parcela de uma compra. */
    private YearMonth referenciaDaCompra(Cartao cartao, LocalDate dataCompra) {
        int diaFech = Math.min(cartao.getDiaFechamento(), dataCompra.lengthOfMonth());
        LocalDate fechMes = LocalDate.of(dataCompra.getYear(), dataCompra.getMonth(), diaFech);
        if (dataCompra.isAfter(fechMes)) {
            // depois do fechamento -> entra na fatura do mes seguinte
            return YearMonth.from(dataCompra).plusMonths(1);
        }
        return YearMonth.from(dataCompra);
    }

    private LocalDate ajustarDia(YearMonth ym, int dia) {
        int diaAjustado = Math.min(dia, ym.lengthOfMonth());
        return ym.atDay(diaAjustado);
    }
}
