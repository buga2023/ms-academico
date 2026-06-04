package com.ucsal.academico.dto;

import jakarta.validation.constraints.NotBlank;

public record IesRequest(
        @NotBlank String nome,
        String endereco,
        String telefone
) {}
