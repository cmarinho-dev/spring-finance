package br.com.financas.api.controller;

import br.com.financas.api.dto.TransacaoCartaoRequest;
import br.com.financas.api.dto.TransacaoCartaoResponse;
import br.com.financas.service.TransacaoCartaoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes-cartao")
@RequiredArgsConstructor
@Tag(name = "Transacoes de Cartao", description = "Compras realizadas no cartao de credito (com suporte a parcelamento)")
public class TransacaoCartaoController {

    private final TransacaoCartaoService service;

    @GetMapping
    public List<TransacaoCartaoResponse> listar(@RequestParam(required = false) Long cartaoId) {
        return service.listar(cartaoId);
    }

    @GetMapping("/{id}")
    public TransacaoCartaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<TransacaoCartaoResponse> criar(@Valid @RequestBody TransacaoCartaoRequest req) {
        var criada = service.criar(req);
        return ResponseEntity.created(URI.create("/api/transacoes-cartao/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public TransacaoCartaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody TransacaoCartaoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
