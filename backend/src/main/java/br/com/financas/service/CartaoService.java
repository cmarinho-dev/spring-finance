package br.com.financas.service;

import br.com.financas.api.dto.CartaoRequest;
import br.com.financas.api.dto.CartaoResponse;
import br.com.financas.api.exception.ResourceNotFoundException;
import br.com.financas.domain.entity.Cartao;
import br.com.financas.domain.repository.CartaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartaoService {

    private final CartaoRepository repository;
    private final UsuarioLogadoService usuarioLogadoService;

    @Transactional(readOnly = true)
    public List<CartaoResponse> listar(boolean apenasAtivos) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        var cartoes = apenasAtivos 
                ? repository.findByUsuarioIdAndAtivoTrue(usuarioId) 
                : repository.findByUsuarioId(usuarioId);
        return cartoes.stream().map(CartaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CartaoResponse buscar(Long id) {
        return CartaoResponse.from(buscarEntidade(id));
    }

    public Cartao buscarEntidade(Long id) {
        Long usuarioId = usuarioLogadoService.getUsuarioLogadoId();
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> ResourceNotFoundException.of("Cartao", id));
    }

    public CartaoResponse criar(CartaoRequest req) {
        var cartao = Cartao.builder()
                .usuario(usuarioLogadoService.getUsuarioLogado())
                .apelido(req.apelido())
                .ultimosQuatroDigitos(req.ultimosQuatroDigitos())
                .bandeira(req.bandeira())
                .limiteTotal(req.limiteTotal())
                .diaFechamento(req.diaFechamento())
                .diaVencimento(req.diaVencimento())
                .diasAlertaFechamento(req.diasAlertaFechamento() != null ? req.diasAlertaFechamento() : 3)
                .diasAlertaVencimento(req.diasAlertaVencimento() != null ? req.diasAlertaVencimento() : 5)
                .ativo(req.ativo() != null ? req.ativo() : true)
                .build();
        return CartaoResponse.from(repository.save(cartao));
    }

    public CartaoResponse atualizar(Long id, CartaoRequest req) {
        var c = buscarEntidade(id);
        c.setApelido(req.apelido());
        c.setUltimosQuatroDigitos(req.ultimosQuatroDigitos());
        c.setBandeira(req.bandeira());
        c.setLimiteTotal(req.limiteTotal());
        c.setDiaFechamento(req.diaFechamento());
        c.setDiaVencimento(req.diaVencimento());
        if (req.diasAlertaFechamento() != null) c.setDiasAlertaFechamento(req.diasAlertaFechamento());
        if (req.diasAlertaVencimento() != null) c.setDiasAlertaVencimento(req.diasAlertaVencimento());
        if (req.ativo() != null) c.setAtivo(req.ativo());
        return CartaoResponse.from(repository.save(c));
    }

    public void deletar(Long id) {
        var c = buscarEntidade(id);
        repository.delete(c);
    }
}
