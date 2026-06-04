package com.ucsal.academico.dto;

import jakarta.validation.constraints.NotNull;

public record MatrizDisciplinaRequest(
        @NotNull Long disciplinaId,
        Long preRequisitoId
) {}
