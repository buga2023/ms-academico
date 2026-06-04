package com.ucsal.academico.controller;

import com.ucsal.academico.dto.IesRequest;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.service.IesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ies")
@RequiredArgsConstructor
@Tag(name = "IES", description = "Gerenciamento de Instituições de Ensino Superior")
public class IesController {

    private final IesService iesService;

    @GetMapping
    @Operation(summary = "Listar todas as IES")
    public ResponseEntity<List<IesResponse>> findAll() {
        return ResponseEntity.ok(iesService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar IES por ID")
    public ResponseEntity<IesResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(iesService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova IES")
    public ResponseEntity<IesResponse> create(@Valid @RequestBody IesRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iesService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar IES")
    public ResponseEntity<IesResponse> update(@PathVariable Long id, @Valid @RequestBody IesRequest request) {
        return ResponseEntity.ok(iesService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover IES")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        iesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
