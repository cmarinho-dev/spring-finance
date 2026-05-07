package br.com.financas.api.controller;

import br.com.financas.api.dto.ContaRecorrenteRequest;
import br.com.financas.api.dto.ContaRecorrenteResponse;
import br.com.financas.api.dto.PagamentoContaRequest;
import br.com.financas.domain.entity.PagamentoConta;
import br.com.financas.service.ContaRecorrenteService;
import br.com.financas.service.PagamentoContaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contas-recorrentes")
@RequiredArgsConstructor
@Tag(name = "Contas Recorrentes", description = "Gestao de contas mensais fixas (aluguel, agua, luz, internet, etc.)")
public class ContaRecorrenteController {

    private final ContaRecorrenteService service;
    private final PagamentoContaService pagamentoService;

    @GetMapping
    public List<ContaRecorrenteResponse> listar(
            @RequestParam(name = "apenasAtivas", defaultValue = "false") boolean apenasAtivas) {
        return service.listar(apenasAtivas);
    }

    @GetMapping("/{id}")
    public ContaRecorrenteResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ContaRecorrenteResponse> criar(@Valid @RequestBody ContaRecorrenteRequest req) {
        var criada = service.criar(req);
        return ResponseEntity.created(URI.create("/api/contas-recorrentes/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public ContaRecorrenteResponse atualizar(@PathVariable Long id, @Valid @RequestBody ContaRecorrenteRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<PagamentoConta> pagar(@PathVariable Long id, @Valid @RequestBody PagamentoContaRequest req) {
        if (!id.equals(req.contaId())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(pagamentoService.registrarPagamento(req));
    }

    @DeleteMapping("/pagamentos/{pagamentoId}")
    public ResponseEntity<Void> deletarPagamento(@PathVariable Long pagamentoId) {
        pagamentoService.deletarPagamento(pagamentoId);
        return ResponseEntity.noContent().build();
    }
}
