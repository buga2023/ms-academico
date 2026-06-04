package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;

import java.time.LocalDateTime;

public record DisciplinaResponse(
        Long id,
        String sigla,
        String descricao,
        int cargaHoraria,
        Long escolaId,
        String nomeEscola,
        StatusEnum status,
        LocalDateTime dataCadastro
) {}
