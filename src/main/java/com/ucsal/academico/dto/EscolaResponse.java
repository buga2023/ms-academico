package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;

import java.time.LocalDateTime;

public record EscolaResponse(
        Long id,
        String nome,
        String coordenadorResponsavel,
        StatusEnum status,
        IesResponse ies,
        LocalDateTime dataCadastro
) {}
