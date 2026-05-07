package br.com.financas.api.controller;

import br.com.financas.api.dto.CartaoRequest;
import br.com.financas.api.dto.CartaoResponse;
import br.com.financas.service.CartaoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cartoes")
@RequiredArgsConstructor
@Tag(name = "Cartoes", description = "Gestao de cartoes de credito (apelido, limite, fechamento, vencimento)")
public class CartaoController {

    private final CartaoService service;

    @GetMapping
    public List<CartaoResponse> listar(@RequestParam(name = "apenasAtivos", defaultValue = "false") boolean apenasAtivos) {
        return service.listar(apenasAtivos);
    }

    @GetMapping("/{id}")
    public CartaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<CartaoResponse> criar(@Valid @RequestBody CartaoRequest req) {
        var criado = service.criar(req);
        return ResponseEntity.created(URI.create("/api/cartoes/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public CartaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody CartaoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
