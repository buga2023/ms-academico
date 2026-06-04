package com.ucsal.academico.dto;

import com.ucsal.academico.entity.StatusEnum;

import java.time.LocalDateTime;

public record MatrizResponse(
        Long id,
        String nome,
        String descricao,
        Long cursoId,
        String nomeCurso,
        StatusEnum status,
        LocalDateTime dataCadastro
) {}
