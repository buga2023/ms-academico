package com.ucsal.academico.service;

import com.ucsal.academico.dto.EscolaRequest;
import com.ucsal.academico.dto.EscolaResponse;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
import com.ucsal.academico.repository.EscolaRepository;
import com.ucsal.academico.repository.IesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EscolaService {

    private final EscolaRepository escolaRepository;
    private final IesRepository iesRepository;
    private final CursoRepository cursoRepository;

    public List<EscolaResponse> findAll() {
        return escolaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public EscolaResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public EscolaResponse create(EscolaRequest request) {
        if (escolaRepository.existsByNome(request.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe uma escola com o nome: " + request.nome());
        }
        Ies ies = findIesById(request.iesId());
        Escola escola = Escola.builder()
                .nome(request.nome())
                .coordenadorResponsavel(request.coordenadorResponsavel())
                .status(request.status() != null ? request.status() : StatusEnum.ATIVO)
                .ies(ies)
                .build();
        return toResponse(escolaRepository.save(escola));
    }

    @Transactional
    public EscolaResponse update(Long id, EscolaRequest request) {
        Escola escola = findEntityById(id);
        Ies ies = findIesById(request.iesId());

        if (request.status() == StatusEnum.INATIVO) {
            boolean hasActiveCursos = cursoRepository.existsByEscolaIdAndStatus(id, StatusEnum.ATIVO);
            if (hasActiveCursos) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Não é possível inativar a escola pois há cursos ativos vinculados a ela.");
            }
        }

        escola.setNome(request.nome());
        escola.setCoordenadorResponsavel(request.coordenadorResponsavel());
        escola.setStatus(request.status() != null ? request.status() : escola.getStatus());
        escola.setIes(ies);
        return toResponse(escolaRepository.save(escola));
    }

    @Transactional
    public void delete(Long id) {
        Escola escola = findEntityById(id);
        escola.setStatus(StatusEnum.INATIVO);
        escolaRepository.save(escola);
    }

    private Escola findEntityById(Long id) {
        return escolaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Escola não encontrada com id: " + id));
    }

    private Ies findIesById(Long iesId) {
        return iesRepository.findById(iesId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "IES não encontrada com id: " + iesId));
    }

    public EscolaResponse toResponse(Escola escola) {
        IesResponse iesResponse = new IesResponse(
                escola.getIes().getId(),
                escola.getIes().getNome(),
                escola.getIes().getEndereco(),
                escola.getIes().getTelefone()
        );
        return new EscolaResponse(
                escola.getId(),
                escola.getNome(),
                escola.getCoordenadorResponsavel(),
                escola.getStatus(),
                iesResponse,
                escola.getDataCadastro()
        );
    }
}
