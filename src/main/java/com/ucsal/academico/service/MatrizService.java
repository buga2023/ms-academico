package com.ucsal.academico.service;

import com.ucsal.academico.dto.MatrizDisciplinaRequest;
import com.ucsal.academico.dto.MatrizRequest;
import com.ucsal.academico.dto.MatrizResponse;
import com.ucsal.academico.entity.Curso;
import com.ucsal.academico.entity.Disciplina;
import com.ucsal.academico.entity.MatrizCurricular;
import com.ucsal.academico.entity.MatrizDisciplina;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
import com.ucsal.academico.repository.DisciplinaRepository;
import com.ucsal.academico.repository.MatrizCurricularRepository;
import com.ucsal.academico.repository.MatrizDisciplinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatrizService {

    private final MatrizCurricularRepository matrizRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatrizDisciplinaRepository matrizDisciplinaRepository;

    public List<MatrizResponse> findAll() {
        return matrizRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public MatrizResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public MatrizResponse create(MatrizRequest request) {
        Curso curso = findCursoById(request.cursoId());
        StatusEnum status = request.status() != null ? request.status() : StatusEnum.ATIVO;

        if (status == StatusEnum.ATIVO) {
            desativarMatrizAtiva(request.cursoId());
        }

        MatrizCurricular matriz = MatrizCurricular.builder()
                .nome(request.nome())
                .descricao(request.descricao())
                .curso(curso)
                .status(status)
                .build();
        return toResponse(matrizRepository.save(matriz));
    }

    @Transactional
    public MatrizResponse update(Long id, MatrizRequest request) {
        MatrizCurricular matriz = findEntityById(id);
        Curso curso = findCursoById(request.cursoId());
        StatusEnum novoStatus = request.status() != null ? request.status() : matriz.getStatus();

        if (novoStatus == StatusEnum.ATIVO && matriz.getStatus() != StatusEnum.ATIVO) {
            desativarMatrizAtiva(request.cursoId());
        }

        matriz.setNome(request.nome());
        matriz.setDescricao(request.descricao());
        matriz.setCurso(curso);
        matriz.setStatus(novoStatus);
        return toResponse(matrizRepository.save(matriz));
    }

    @Transactional
    public void delete(Long id) {
        MatrizCurricular matriz = findEntityById(id);
        matriz.setStatus(StatusEnum.INATIVO);
        matrizRepository.save(matriz);
    }

    @Transactional
    public void addDisciplina(Long matrizId, MatrizDisciplinaRequest request) {
        MatrizCurricular matriz = findEntityById(matrizId);
        Disciplina disciplina = findDisciplinaById(request.disciplinaId());

        Disciplina preRequisito = null;
        if (request.preRequisitoId() != null) {
            preRequisito = findDisciplinaById(request.preRequisitoId());
        }

        MatrizDisciplina matrizDisciplina = MatrizDisciplina.builder()
                .matriz(matriz)
                .disciplina(disciplina)
                .preRequisito(preRequisito)
                .build();
        matrizDisciplinaRepository.save(matrizDisciplina);
    }

    @Transactional
    public void removeDisciplina(Long matrizId, Long disciplinaId) {
        findEntityById(matrizId);
        findDisciplinaById(disciplinaId);
        matrizDisciplinaRepository.deleteByMatrizIdAndDisciplinaId(matrizId, disciplinaId);
    }

    private void desativarMatrizAtiva(Long cursoId) {
        matrizRepository.findByCursoIdAndStatus(cursoId, StatusEnum.ATIVO)
                .ifPresent(m -> {
                    m.setStatus(StatusEnum.INATIVO);
                    matrizRepository.save(m);
                });
    }

    private MatrizCurricular findEntityById(Long id) {
        return matrizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matriz curricular não encontrada com id: " + id));
    }

    private Curso findCursoById(Long cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado com id: " + cursoId));
    }

    private Disciplina findDisciplinaById(Long disciplinaId) {
        return disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada com id: " + disciplinaId));
    }

    private MatrizResponse toResponse(MatrizCurricular matriz) {
        return new MatrizResponse(
                matriz.getId(),
                matriz.getNome(),
                matriz.getDescricao(),
                matriz.getCurso().getId(),
                matriz.getCurso().getSigla(),
                matriz.getStatus(),
                matriz.getDataCadastro()
        );
    }
}
