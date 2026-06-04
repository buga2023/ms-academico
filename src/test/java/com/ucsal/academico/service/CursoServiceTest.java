package com.ucsal.academico.service;

import com.ucsal.academico.dto.CursoRequest;
import com.ucsal.academico.dto.CursoResponse;
import com.ucsal.academico.entity.Curso;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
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
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private EscolaRepository escolaRepository;

    @InjectMocks
    private CursoService cursoService;

    private Escola escola;
    private Curso curso;

    @BeforeEach
    void setUp() {
        Ies ies = Ies.builder()
                .id(1L)
                .nome("UCSAL")
                .build();

        escola = Escola.builder()
                .id(1L)
                .nome("Escola de Engenharia")
                .coordenadorResponsavel("Prof. Teste")
                .status(StatusEnum.ATIVO)
                .ies(ies)
                .dataCadastro(LocalDateTime.now())
                .build();

        curso = Curso.builder()
                .id(1L)
                .sigla("ENG")
                .descricao("Engenharia de Software")
                .turno("NOTURNO")
                .coordenadorCurso("Prof. Coord")
                .escola(escola)
                .status(StatusEnum.ATIVO)
                .dataCadastro(LocalDateTime.now())
                .build();
    }

    @Test
    void findAll_returnsListOfCursoResponse() {
        when(cursoRepository.findAll()).thenReturn(List.of(curso));

        List<CursoResponse> result = cursoService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).sigla()).isEqualTo("ENG");
    }

    @Test
    void findAll_returnsEmptyList_whenNoCursos() {
        when(cursoRepository.findAll()).thenReturn(List.of());

        List<CursoResponse> result = cursoService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsCursoResponse_whenFound() {
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));

        CursoResponse result = cursoService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.sigla()).isEqualTo("ENG");
        assertThat(result.status()).isEqualTo(StatusEnum.ATIVO);
    }

    @Test
    void findById_throwsResponseStatusException_whenNotFound() {
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cursoService.findById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_savesAndReturnsCursoResponse() {
        CursoRequest request = new CursoRequest("ENG", "Engenharia", "NOTURNO", "Prof.", 1L, StatusEnum.ATIVO);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(cursoRepository.save(any(Curso.class))).thenReturn(curso);

        CursoResponse result = cursoService.create(request);

        assertThat(result).isNotNull();
        verify(cursoRepository, times(1)).save(any(Curso.class));
    }

    @Test
    void create_usesDefaultStatusAtivo_whenStatusIsNull() {
        CursoRequest request = new CursoRequest("ENG", "Engenharia", "NOTURNO", "Prof.", 1L, null);
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(cursoRepository.save(any(Curso.class))).thenReturn(curso);

        CursoResponse result = cursoService.create(request);

        assertThat(result).isNotNull();
        verify(cursoRepository).save(argThat(c -> c.getStatus() == StatusEnum.ATIVO));
    }

    @Test
    void update_updatesAndReturnsCursoResponse() {
        CursoRequest request = new CursoRequest("ENG2", "Engenharia Atualizada", "DIURNO", "Prof. Novo", 1L, StatusEnum.ATIVO);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
        when(cursoRepository.save(any(Curso.class))).thenReturn(curso);

        CursoResponse result = cursoService.update(1L, request);

        assertThat(result).isNotNull();
        verify(cursoRepository, times(1)).save(any(Curso.class));
    }

    @Test
    void update_throwsResponseStatusException_whenCursoNotFound() {
        CursoRequest request = new CursoRequest("ENG", "Desc", "NOTURNO", "Prof.", 1L, StatusEnum.ATIVO);
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cursoService.update(99L, request))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void delete_setsStatusInativo() {
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoRepository.save(any(Curso.class))).thenReturn(curso);

        cursoService.delete(1L);

        assertThat(curso.getStatus()).isEqualTo(StatusEnum.INATIVO);
        verify(cursoRepository, times(1)).save(curso);
    }

    @Test
    void delete_throwsResponseStatusException_whenNotFound() {
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cursoService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
