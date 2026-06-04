package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatrizRequest(
        @NotBlank String nome,
        String descricao,
        @NotNull Long cursoId,
        StatusEnum status
) {}
