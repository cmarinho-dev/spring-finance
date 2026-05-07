package br.com.financas.service;

import br.com.financas.api.dto.PagamentoContaRequest;
import br.com.financas.api.exception.BusinessException;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.PagamentoConta;
import br.com.financas.domain.repository.PagamentoContaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PagamentoContaService {

    private final PagamentoContaRepository repository;
    private final ContaRecorrenteService contaService;

    public PagamentoConta registrarPagamento(PagamentoContaRequest req) {
        var conta = contaService.buscarEntidade(req.contaId());
        // valida formato YearMonth
        YearMonth.parse(req.anoMesReferencia());

        repository.findByContaIdAndAnoMesReferencia(req.contaId(), req.anoMesReferencia())
                .ifPresent(p -> { throw new BusinessException("Esta conta ja foi paga em " + req.anoMesReferencia()); });

        var p = PagamentoConta.builder()
                .conta(conta)
                .anoMesReferencia(req.anoMesReferencia())
                .valorPago(req.valorPago())
                .dataPagamento(req.dataPagamento())
                .observacao(req.observacao())
                .build();
        return repository.save(p);
    }

    public void deletarPagamento(Long id) {
        var p = repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Pagamento de conta", id));
        repository.delete(p);
    }

    @Transactional(readOnly = true)
    public List<PagamentoConta> listarDoMes(String anoMesReferencia) {
        YearMonth.parse(anoMesReferencia);
        return repository.findByAnoMesReferencia(anoMesReferencia);
    }

    @Transactional(readOnly = true)
    public boolean estaPaga(Long contaId, String anoMesReferencia) {
        return repository.findByContaIdAndAnoMesReferencia(contaId, anoMesReferencia).isPresent();
    }
}
