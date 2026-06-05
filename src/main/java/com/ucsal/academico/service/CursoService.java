package com.ucsal.academico.service;

import com.ucsal.academico.dto.CursoRequest;
import com.ucsal.academico.dto.CursoResponse;
import com.ucsal.academico.entity.Curso;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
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
public class CursoService {

    private final CursoRepository cursoRepository;
    private final EscolaRepository escolaRepository;

    public List<CursoResponse> findAll() {
        return cursoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CursoResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public CursoResponse create(CursoRequest request) {
        Escola escola = findEscolaById(request.escolaId());
        Curso curso = Curso.builder()
                .sigla(request.sigla())
                .descricao(request.descricao())
                .turno(request.turno())
                .coordenadorCurso(request.coordenadorCurso())
                .escola(escola)
                .status(request.status() != null ? request.status() : StatusEnum.ATIVO)
                .build();
        return toResponse(cursoRepository.save(curso));
    }

    @Transactional
    public CursoResponse update(Long id, CursoRequest request) {
        Curso curso = findEntityById(id);
        Escola escola = findEscolaById(request.escolaId());
        curso.setSigla(request.sigla());
        curso.setDescricao(request.descricao());
        curso.setTurno(request.turno());
        curso.setCoordenadorCurso(request.coordenadorCurso());
        curso.setEscola(escola);
        curso.setStatus(request.status() != null ? request.status() : curso.getStatus());
        return toResponse(cursoRepository.save(curso));
    }

    @Transactional
    public void delete(Long id) {
        Curso curso = findEntityById(id);
        curso.setStatus(StatusEnum.INATIVO);
        cursoRepository.save(curso);
    }

    private Curso findEntityById(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado com id: " + id));
    }

    private Escola findEscolaById(Long escolaId) {
        return escolaRepository.findById(escolaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Escola não encontrada com id: " + escolaId));
    }

    private CursoResponse toResponse(Curso curso) {
        return new CursoResponse(
                curso.getId(),
                curso.getSigla(),
                curso.getDescricao(),
                curso.getTurno(),
                curso.getCoordenadorCurso(),
                curso.getEscola().getId(),
                curso.getEscola().getNome(),
                curso.getStatus(),
                curso.getDataCadastro()
        );
    }
}
