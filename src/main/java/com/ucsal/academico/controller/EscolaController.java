package com.ucsal.academico.controller;

import com.ucsal.academico.dto.EscolaRequest;
import com.ucsal.academico.dto.EscolaResponse;
import com.ucsal.academico.service.EscolaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/escolas")
@RequiredArgsConstructor
@Tag(name = "Escolas", description = "Gerenciamento de Escolas vinculadas à IES")
public class EscolaController {

    private final EscolaService escolaService;

    @GetMapping
    @Operation(summary = "Listar todas as escolas")
    public ResponseEntity<List<EscolaResponse>> findAll() {
        return ResponseEntity.ok(escolaService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar escola por ID")
    public ResponseEntity<EscolaResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(escolaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova escola")
    public ResponseEntity<EscolaResponse> create(@Valid @RequestBody EscolaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(escolaService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar escola")
    public ResponseEntity<EscolaResponse> update(@PathVariable Long id, @Valid @RequestBody EscolaRequest request) {
        return ResponseEntity.ok(escolaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativar escola")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        escolaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
