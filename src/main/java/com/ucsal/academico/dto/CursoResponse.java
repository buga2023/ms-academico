package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;

import java.time.LocalDateTime;

public record CursoResponse(
        Long id,
        String sigla,
        String descricao,
        String turno,
        String coordenadorCurso,
        Long escolaId,
        String nomeEscola,
        StatusEnum status,
        LocalDateTime dataCadastro
) {}
