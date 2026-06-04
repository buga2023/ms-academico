package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EscolaRequest(
        @NotBlank String nome,
        @NotBlank String coordenadorResponsavel,
        @NotNull Long iesId,
        StatusEnum status
) {}
