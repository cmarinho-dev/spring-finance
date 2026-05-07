package br.com.financas.service;

import br.com.financas.api.dto.ContaRecorrenteRequest;
import br.com.financas.api.dto.ContaRecorrenteResponse;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.ContaRecorrente;
import br.com.financas.domain.repository.ContaRecorrenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContaRecorrenteService {

    private final ContaRecorrenteRepository repository;
    private final UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<ContaRecorrenteResponse> listar(boolean apenasAtivas) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        var contas = apenasAtivas 
                ? repository.findByUsuarioIdAndAtivaTrue(usuarioId) 
                : repository.findByUsuarioId(usuarioId);
        return contas.stream().map(ContaRecorrenteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ContaRecorrenteResponse buscar(Long id) {
        return ContaRecorrenteResponse.from(buscarEntidade(id));
    }

    public ContaRecorrente buscarEntidade(Long id) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> ResourceNotFoundException.of("Conta recorrente", id));
    }

    public ContaRecorrenteResponse criar(ContaRecorrenteRequest req) {
        var conta = ContaRecorrente.builder()
                .usuario(usuarioLogadoService.getUsuarioLogado())
                .descricao(req.descricao())
                .valor(req.valor())
                .diaVencimento(req.diaVencimento())
                .categoria(req.categoria())
                .diasAlerta(req.diasAlerta() != null ? req.diasAlerta() : 3)
                .dataInicio(req.dataInicio())
                .dataFim(req.dataFim())
                .ativa(req.ativa() != null ? req.ativa() : true)
                .observacao(req.observacao())
                .build();
        return ContaRecorrenteResponse.from(repository.save(conta));
    }

    public ContaRecorrenteResponse atualizar(Long id, ContaRecorrenteRequest req) {
        var conta = buscarEntidade(id);
        conta.setDescricao(req.descricao());
        conta.setValor(req.valor());
        conta.setDiaVencimento(req.diaVencimento());
        conta.setCategoria(req.categoria());
        if (req.diasAlerta() != null) conta.setDiasAlerta(req.diasAlerta());
        conta.setDataInicio(req.dataInicio());
        conta.setDataFim(req.dataFim());
        if (req.ativa() != null) conta.setAtiva(req.ativa());
        conta.setObservacao(req.observacao());
        return ContaRecorrenteResponse.from(repository.save(conta));
    }

    public void deletar(Long id) {
        var conta = buscarEntidade(id);
        repository.delete(conta);
    }
}
