package br.com.financas.service;

import br.com.financas.api.dto.GastoExcepcionalRequest;
import br.com.financas.api.dto.GastoExcepcionalResponse;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.GastoExcepcional;
import br.com.financas.domain.repository.GastoExcepcionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GastoExcepcionalService {

    private final GastoExcepcionalRepository repository;
    private final UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<GastoExcepcionalResponse> listar(LocalDate inicio, LocalDate fim) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        var lista = (inicio != null && fim != null)
                ? repository.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, inicio, fim)
                : repository.findByUsuarioIdOrderByDataDesc(usuarioId);
        return lista.stream().map(GastoExcepcionalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public GastoExcepcionalResponse buscar(Long id) {
        return GastoExcepcionalResponse.from(buscarEntidade(id));
    }

    public GastoExcepcional buscarEntidade(Long id) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> ResourceNotFoundException.of("Gasto excepcional", id));
    }

    public GastoExcepcionalResponse criar(GastoExcepcionalRequest req) {
        var g = GastoExcepcional.builder()
                .usuario(usuarioLogadoService.getUsuarioLogado())
                .descricao(req.descricao())
                .valor(req.valor())
                .data(req.data())
                .categoria(req.categoria())
                .formaPagamento(req.formaPagamento())
                .observacao(req.observacao())
                .build();
        return GastoExcepcionalResponse.from(repository.save(g));
    }

    public GastoExcepcionalResponse atualizar(Long id, GastoExcepcionalRequest req) {
        var g = buscarEntidade(id);
        g.setDescricao(req.descricao());
        g.setValor(req.valor());
        g.setData(req.data());
        g.setCategoria(req.categoria());
        g.setFormaPagamento(req.formaPagamento());
        g.setObservacao(req.observacao());
        return GastoExcepcionalResponse.from(repository.save(g));
    }

    public void deletar(Long id) {
        repository.delete(buscarEntidade(id));
    }
}
