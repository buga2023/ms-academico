package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequest(
        @NotBlank String sigla,
        String descricao,
        @Positive int cargaHoraria,
        @NotNull Long escolaId,
        StatusEnum status
) {}
