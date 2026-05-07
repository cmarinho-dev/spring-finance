package br.com.financas.service;

import br.com.financas.api.dto.DashboardResponse;
import br.com.financas.api.dto.FaturaResponse;
import br.com.financas.domain.entity.ContaRecorrente;
import br.com.financas.domain.enums.Categoria;
import br.com.financas.domain.repository.CartaoRepository;
import br.com.financas.domain.repository.ContaRecorrenteRepository;
import br.com.financas.domain.repository.GastoExcepcionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ContaRecorrenteRepository contaRepo;
    private final CartaoRepository cartaoRepo;
    private final GastoExcepcionalRepository gastoRepo;
    private final FaturaService faturaService;
    private final AlertaService alertaService;
    private final UsuarioLogadoService usuarioLogadoService;

    public DashboardResponse resumoMensal(YearMonth referencia) {
        if (referencia == null) referencia = YearMonth.from(LocalDate.now());
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();

        LocalDate inicio = referencia.atDay(1);
        LocalDate fim = referencia.atEndOfMonth();

        // Total de contas recorrentes ativas no mes
        BigDecimal totalContas = contaRepo.findByUsuarioIdAndAtivaTrue(usuarioId).stream()
                .filter(c -> contaAtivaNoMes(c, inicio, fim))
                .map(ContaRecorrente::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Faturas de todos os cartoes ativos para a referencia
        final YearMonth ref = referencia;
        List<FaturaResponse> faturas = cartaoRepo.findByUsuarioIdAndAtivoTrue(usuarioId).stream()
                .map(c -> faturaService.calcular(c.getId(), ref))
                .toList();

        BigDecimal totalFaturas = faturas.stream()
                .map(FaturaResponse::valorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Gastos excepcionais no mes
        var gastos = gastoRepo.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, inicio, fim);
        BigDecimal totalGastos = gastos.stream()
                .map(g -> g.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGeral = totalContas.add(totalFaturas).add(totalGastos);

        // Totais por categoria
        Map<Categoria, BigDecimal> porCategoria = new EnumMap<>(Categoria.class);
        contaRepo.findByUsuarioIdAndAtivaTrue(usuarioId).stream()
                .filter(c -> contaAtivaNoMes(c, inicio, fim))
                .forEach(c -> porCategoria.merge(c.getCategoria(), c.getValor(), BigDecimal::add));
        gastos.forEach(g -> porCategoria.merge(g.getCategoria(), g.getValor(), BigDecimal::add));
        faturas.forEach(f -> f.itens()
                .forEach(it -> porCategoria.merge(it.categoria(), it.valorParcela(), BigDecimal::add)));

        return new DashboardResponse(
                referencia.toString(),
                totalContas,
                totalFaturas,
                totalGastos,
                totalGeral,
                porCategoria,
                alertaService.alertasAtivos(),
                faturas
        );
    }

    private boolean contaAtivaNoMes(ContaRecorrente c, LocalDate inicioMes, LocalDate fimMes) {
        if (c.getDataInicio() != null && c.getDataInicio().isAfter(fimMes)) return false;
        if (c.getDataFim() != null && c.getDataFim().isBefore(inicioMes)) return false;
        return true;
    }
}
