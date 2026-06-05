package com.ucsal.academico.service;

import com.ucsal.academico.dto.DisciplinaRequest;
import com.ucsal.academico.dto.DisciplinaResponse;
import com.ucsal.academico.entity.Disciplina;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.DisciplinaRepository;
import com.ucsal.academico.repository.EscolaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final EscolaRepository escolaRepository;

    public List<DisciplinaResponse> findAll() {
        return disciplinaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public DisciplinaResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public DisciplinaResponse create(DisciplinaRequest request) {
        Escola escola = findEscolaById(request.escolaId());
        Disciplina disciplina = Disciplina.builder()
                .sigla(request.sigla())
                .descricao(request.descricao())
                .cargaHoraria(request.cargaHoraria())
                .escola(escola)
                .status(request.status() != null ? request.status() : StatusEnum.ATIVO)
                .build();
        return toResponse(disciplinaRepository.save(disciplina));
    }

    @Transactional
    public DisciplinaResponse update(Long id, DisciplinaRequest request) {
        Disciplina disciplina = findEntityById(id);
        Escola escola = findEscolaById(request.escolaId());
        disciplina.setSigla(request.sigla());
        disciplina.setDescricao(request.descricao());
        disciplina.setCargaHoraria(request.cargaHoraria());
        disciplina.setEscola(escola);
        disciplina.setStatus(request.status() != null ? request.status() : disciplina.getStatus());
        return toResponse(disciplinaRepository.save(disciplina));
    }

    @Transactional
    public void delete(Long id) {
        Disciplina disciplina = findEntityById(id);
        disciplina.setStatus(StatusEnum.INATIVO);
        disciplinaRepository.save(disciplina);
    }

    private Disciplina findEntityById(Long id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada com id: " + id));
    }

    private Escola findEscolaById(Long escolaId) {
        return escolaRepository.findById(escolaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Escola não encontrada com id: " + escolaId));
    }

    private DisciplinaResponse toResponse(Disciplina disciplina) {
        return new DisciplinaResponse(
                disciplina.getId(),
                disciplina.getSigla(),
                disciplina.getDescricao(),
                disciplina.getCargaHoraria(),
                disciplina.getEscola().getId(),
                disciplina.getEscola().getNome(),
                disciplina.getStatus(),
                disciplina.getDataCadastro()
        );
    }
}
