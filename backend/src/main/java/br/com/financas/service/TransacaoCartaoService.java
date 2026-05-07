package br.com.financas.service;

import br.com.financas.api.dto.TransacaoCartaoRequest;
import br.com.financas.api.dto.TransacaoCartaoResponse;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.TransacaoCartao;
import br.com.financas.domain.repository.TransacaoCartaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransacaoCartaoService {

    private final TransacaoCartaoRepository repository;
    private final CartaoService cartaoService;

    @Transactional(readOnly = true)
    public List<TransacaoCartaoResponse> listar(Long cartaoId) {
        var lista = (cartaoId != null)
                ? repository.findByCartaoId(cartaoId)
                : repository.findAll();
        return lista.stream().map(TransacaoCartaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TransacaoCartaoResponse buscar(Long id) {
        return TransacaoCartaoResponse.from(buscarEntidade(id));
    }

    public TransacaoCartao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Transacao do cartao", id));
    }

    public TransacaoCartaoResponse criar(TransacaoCartaoRequest req) {
        var cartao = cartaoService.buscarEntidade(req.cartaoId());
        var t = TransacaoCartao.builder()
                .cartao(cartao)
                .descricao(req.descricao())
                .valorTotal(req.valorTotal())
                .dataCompra(req.dataCompra())
                .totalParcelas(req.totalParcelas() != null ? req.totalParcelas() : 1)
                .categoria(req.categoria())
                .observacao(req.observacao())
                .build();
        return TransacaoCartaoResponse.from(repository.save(t));
    }

    public TransacaoCartaoResponse atualizar(Long id, TransacaoCartaoRequest req) {
        var t = buscarEntidade(id);
        var cartao = cartaoService.buscarEntidade(req.cartaoId());
        t.setCartao(cartao);
        t.setDescricao(req.descricao());
        t.setValorTotal(req.valorTotal());
        t.setDataCompra(req.dataCompra());
        t.setTotalParcelas(req.totalParcelas() != null ? req.totalParcelas() : 1);
        t.setCategoria(req.categoria());
        t.setObservacao(req.observacao());
        return TransacaoCartaoResponse.from(repository.save(t));
    }

    public void deletar(Long id) {
        var t = buscarEntidade(id);
        repository.delete(t);
    }
}
