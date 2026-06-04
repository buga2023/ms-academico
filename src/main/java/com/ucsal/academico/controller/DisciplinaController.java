package com.ucsal.academico.controller;

import com.ucsal.academico.dto.DisciplinaRequest;
import com.ucsal.academico.dto.DisciplinaResponse;
import com.ucsal.academico.service.DisciplinaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
@RequiredArgsConstructor
@Tag(name = "Disciplinas", description = "Gerenciamento de Disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    @GetMapping
    @Operation(summary = "Listar todas as disciplinas")
    public ResponseEntity<List<DisciplinaResponse>> findAll() {
        return ResponseEntity.ok(disciplinaService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar disciplina por ID")
    public ResponseEntity<DisciplinaResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(disciplinaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova disciplina")
    public ResponseEntity<DisciplinaResponse> create(@Valid @RequestBody DisciplinaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disciplinaService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar disciplina")
    public ResponseEntity<DisciplinaResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody DisciplinaRequest request) {
        return ResponseEntity.ok(disciplinaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inativar disciplina")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        disciplinaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
