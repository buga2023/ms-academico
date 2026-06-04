package com.ucsal.academico.controller;

import com.ucsal.academico.dto.MatrizDisciplinaRequest;
import com.ucsal.academico.dto.MatrizRequest;
import com.ucsal.academico.dto.MatrizResponse;
import com.ucsal.academico.service.MatrizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matrizes")
@RequiredArgsConstructor
@Tag(name = "Matrizes Curriculares", description = "Gerenciamento de Matrizes Curriculares e suas Disciplinas")
public class MatrizController {

    private final MatrizService matrizService;

    @GetMapping
    @Operation(summary = "Listar todas as matrizes curriculares")
    public ResponseEntity<List<MatrizResponse>> findAll() {
        return ResponseEntity.ok(matrizService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar matriz curricular por ID")
    public ResponseEntity<MatrizResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(matrizService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova matriz curricular")
    public ResponseEntity<MatrizResponse> create(@Valid @RequestBody MatrizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matrizService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar matriz curricular")
    public ResponseEntity<MatrizResponse> update(@PathVariable Long id, @Valid @RequestBody MatrizRequest request) {
        return ResponseEntity.ok(matrizService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativar matriz curricular")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matrizService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/disciplinas")
    @Operation(summary = "Adicionar disciplina à matriz curricular")
    public ResponseEntity<Void> addDisciplina(@PathVariable Long id,
                                               @Valid @RequestBody MatrizDisciplinaRequest request) {
        matrizService.addDisciplina(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{matrizId}/disciplinas/{disciplinaId}")
    @Operation(summary = "Remover disciplina da matriz curricular")
    public ResponseEntity<Void> removeDisciplina(@PathVariable Long matrizId,
                                                  @PathVariable Long disciplinaId) {
        matrizService.removeDisciplina(matrizId, disciplinaId);
        return ResponseEntity.noContent().build();
    }
}
