package com.ucsal.academico.service;

import com.ucsal.academico.dto.EscolaRequest;
import com.ucsal.academico.dto.EscolaResponse;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
import com.ucsal.academico.repository.EscolaRepository;
import com.ucsal.academico.repository.IesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EscolaServiceTest {

    @Mock
    private EscolaRepository escolaRepository;

    @Mock
    private IesRepository iesRepository;

    @Mock
    private CursoRepository cursoRepository;

    @InjectMocks
    private EscolaService escolaService;

    private Ies ies;
    private Escola escola;

    @BeforeEach
    void setUp() {
        ies = Ies.builder()
                .id(1L)
                .nome("UCSAL")
                .endereco("Rua Teste, 123")
                .telefone("71-3333-3333")
                .build();

        escola = Escola.builder()
                .id(1L)
                .nome("Escola de Engenharia")
                .coordenadorResponsavel("Prof. Teste")
                .status(StatusEnum.ATIVO)
                .ies(ies)
                .dataCadastro(LocalDateTime.now())
                .build();
    }

    @Test
    void findAll_returnsListOfEscolaResponse() {
        when(escolaRepository.findAll()).thenReturn(List.of(escola));

        List<EscolaResponse> result = escolaService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).nome()).isEqualTo("Escola de Engenharia");
    }

    @Test
    void findAll_returnsEmptyListWhenNoEscolas() {
        when(escolaRepository.findAll()).thenReturn(List.of());

        List<EscolaResponse> result = escolaService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsEscolaResponse_whenFound() {
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));

        EscolaResponse result = escolaService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.nome()).isEqualTo("Escola de Engenharia");
        assertThat(result.status()).isEqualTo(StatusEnum.ATIVO);
    }

    @Test
    void findById_throwsResponseStatusException_whenNotFound() {
        when(escolaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> escolaService.findById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_savesAndReturnsEscolaResponse() {
        EscolaRequest request = new EscolaRequest("Nova Escola", "Prof. Novo", 1L, StatusEnum.ATIVO);
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

        EscolaResponse result = escolaService.create(request);

        assertThat(result).isNotNull();
        verify(escolaRepository, times(1)).save(any(Escola.class));
    }

    @Test
    void create_usesDefaultStatusAtivo_whenStatusIsNull() {
        EscolaRequest request = new EscolaRequest("Nova Escola", "Prof. Novo", 1L, null);
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

        EscolaResponse result = escolaService.create(request);

        assertThat(result).isNotNull();
        verify(escolaRepository).save(argThat(e -> e.getStatus() == StatusEnum.ATIVO));
    }

    @Test
    void update_updatesAndReturnsEscolaResponse() {
        EscolaRequest request = new EscolaRequest("Escola Atualizada", "Prof. Atualizado", 1L, StatusEnum.ATIVO);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

        EscolaResponse result = escolaService.update(1L, request);

        assertThat(result).isNotNull();
        verify(escolaRepository, times(1)).save(any(Escola.class));
    }

    @Test
    void update_throwsConflict_whenInativandoEscolaComCursosAtivos() {
        EscolaRequest request = new EscolaRequest("Escola", "Prof.", 1L, StatusEnum.INATIVO);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(cursoRepository.existsByEscolaIdAndStatus(eq(1L), eq(StatusEnum.ATIVO))).thenReturn(true);

        assertThatThrownBy(() -> escolaService.update(1L, request))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void delete_setsStatusInativo() {
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

        escolaService.delete(1L);

        assertThat(escola.getStatus()).isEqualTo(StatusEnum.INATIVO);
        verify(escolaRepository, times(1)).save(escola);
    }

    @Test
    void delete_throwsResponseStatusException_whenNotFound() {
        when(escolaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> escolaService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
