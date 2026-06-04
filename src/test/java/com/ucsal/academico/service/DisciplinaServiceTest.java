package com.ucsal.academico.service;

import com.ucsal.academico.dto.DisciplinaRequest;
import com.ucsal.academico.dto.DisciplinaResponse;
import com.ucsal.academico.entity.Disciplina;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.DisciplinaRepository;
import com.ucsal.academico.repository.EscolaRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisciplinaServiceTest {

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @Mock
    private EscolaRepository escolaRepository;

    @InjectMocks
    private DisciplinaService disciplinaService;

    private Escola escola;
    private Disciplina disciplina;

    @BeforeEach
    void setUp() {
        Ies ies = Ies.builder().id(1L).nome("UCSAL").build();
        escola = Escola.builder()
                .id(1L).nome("Escola de Engenharia").status(StatusEnum.ATIVO)
                .ies(ies).dataCadastro(LocalDateTime.now()).build();

        disciplina = Disciplina.builder()
                .id(1L).sigla("MAT01").descricao("Matemática I")
                .cargaHoraria(60).escola(escola).status(StatusEnum.ATIVO)
                .dataCadastro(LocalDateTime.now()).build();
    }

    @Test
    void findAll_returnsListOfDisciplinaResponse() {
        when(disciplinaRepository.findAll()).thenReturn(List.of(disciplina));

        List<DisciplinaResponse> result = disciplinaService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).sigla()).isEqualTo("MAT01");
    }

    @Test
    void findAll_returnsEmptyList_whenNoDisciplinas() {
        when(disciplinaRepository.findAll()).thenReturn(List.of());

        List<DisciplinaResponse> result = disciplinaService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsDisciplinaResponse_whenFound() {
        when(disciplinaRepository.findById(1L)).thenReturn(Optional.of(disciplina));

        DisciplinaResponse result = disciplinaService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.sigla()).isEqualTo("MAT01");
        assertThat(result.cargaHoraria()).isEqualTo(60);
    }

    @Test
    void findById_throwsResponseStatusException_whenNotFound() {
        when(disciplinaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disciplinaService.findById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_savesAndReturnsDisciplinaResponse() {
        DisciplinaRequest request = new DisciplinaRequest("MAT01", "Matemática I", 60, 1L, StatusEnum.ATIVO);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(disciplinaRepository.save(any(Disciplina.class))).thenReturn(disciplina);

        DisciplinaResponse result = disciplinaService.create(request);

        assertThat(result).isNotNull();
        verify(disciplinaRepository, times(1)).save(any(Disciplina.class));
    }

    @Test
    void create_usesDefaultStatusAtivo_whenStatusIsNull() {
        DisciplinaRequest request = new DisciplinaRequest("MAT01", "Matemática I", 60, 1L, null);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(disciplinaRepository.save(any(Disciplina.class))).thenReturn(disciplina);

        DisciplinaResponse result = disciplinaService.create(request);

        assertThat(result).isNotNull();
        verify(disciplinaRepository).save(argThat(d -> d.getStatus() == StatusEnum.ATIVO));
    }

    @Test
    void update_updatesAndReturnsDisciplinaResponse() {
        DisciplinaRequest request = new DisciplinaRequest("MAT02", "Matemática II", 80, 1L, StatusEnum.ATIVO);
        when(disciplinaRepository.findById(1L)).thenReturn(Optional.of(disciplina));
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(disciplinaRepository.save(any(Disciplina.class))).thenReturn(disciplina);

        DisciplinaResponse result = disciplinaService.update(1L, request);

        assertThat(result).isNotNull();
        verify(disciplinaRepository, times(1)).save(any(Disciplina.class));
    }

    @Test
    void update_throwsResponseStatusException_whenDisciplinaNotFound() {
        DisciplinaRequest request = new DisciplinaRequest("MAT01", "Desc", 60, 1L, StatusEnum.ATIVO);
        when(disciplinaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disciplinaService.update(99L, request))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void delete_setsStatusInativo() {
        when(disciplinaRepository.findById(1L)).thenReturn(Optional.of(disciplina));
        when(disciplinaRepository.save(any(Disciplina.class))).thenReturn(disciplina);

        disciplinaService.delete(1L);

        assertThat(disciplina.getStatus()).isEqualTo(StatusEnum.INATIVO);
        verify(disciplinaRepository, times(1)).save(disciplina);
    }

    @Test
    void delete_throwsResponseStatusException_whenNotFound() {
        when(disciplinaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> disciplinaService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
