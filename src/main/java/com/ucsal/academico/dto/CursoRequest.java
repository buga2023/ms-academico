package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CursoRequest(
        @NotBlank String sigla,
        String descricao,
        String turno,
        String coordenadorCurso,
        @NotNull Long escolaId,
        StatusEnum status
) {}
