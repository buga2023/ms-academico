package com.ucsal.academico.service;

import com.ucsal.academico.dto.IesRequest;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.entity.Ies;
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
public class IesService {

    private final IesRepository iesRepository;
    private final EscolaRepository escolaRepository;

    public List<IesResponse> findAll() {
        return iesRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public IesResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public IesResponse create(IesRequest request) {
        if (iesRepository.existsByNome(request.nome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma IES com o nome: " + request.nome());
        }
        Ies ies = Ies.builder()
                .nome(request.nome())
                .endereco(request.endereco())
                .telefone(request.telefone())
                .build();
        return toResponse(iesRepository.save(ies));
    }

    @Transactional
    public IesResponse update(Long id, IesRequest request) {
        Ies ies = findEntityById(id);
        ies.setNome(request.nome());
        ies.setEndereco(request.endereco());
        ies.setTelefone(request.telefone());
        return toResponse(iesRepository.save(ies));
    }

    @Transactional
    public void delete(Long id) {
        Ies ies = findEntityById(id);
        if (escolaRepository.existsByIesId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir a IES pois há escolas vinculadas a ela.");
        }
        iesRepository.delete(ies);
    }

    private Ies findEntityById(Long id) {
        return iesRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "IES não encontrada com id: " + id));
    }

    private IesResponse toResponse(Ies ies) {
        return new IesResponse(ies.getId(), ies.getNome(), ies.getEndereco(), ies.getTelefone());
    }
}
