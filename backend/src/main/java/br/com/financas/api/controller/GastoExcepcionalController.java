package br.com.financas.api.controller;

import br.com.financas.api.dto.GastoExcepcionalRequest;
import br.com.financas.api.dto.GastoExcepcionalResponse;
import br.com.financas.service.GastoExcepcionalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/gastos-excepcionais")
@RequiredArgsConstructor
@Tag(name = "Gastos Excepcionais", description = "Despesas pontuais nao recorrentes (presentes, viagens, consertos, etc.)")
public class GastoExcepcionalController {

    private final GastoExcepcionalService service;

    @GetMapping
    public List<GastoExcepcionalResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.listar(inicio, fim);
    }

    @GetMapping("/{id}")
    public GastoExcepcionalResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<GastoExcepcionalResponse> criar(@Valid @RequestBody GastoExcepcionalRequest req) {
        var criado = service.criar(req);
        return ResponseEntity.created(URI.create("/api/gastos-excepcionais/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public GastoExcepcionalResponse atualizar(@PathVariable Long id, @Valid @RequestBody GastoExcepcionalRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
