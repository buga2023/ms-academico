package com.ucsal.academico.service;

import com.ucsal.academico.dto.MatrizDisciplinaRequest;
import com.ucsal.academico.dto.MatrizRequest;
import com.ucsal.academico.dto.MatrizResponse;
import com.ucsal.academico.entity.Curso;
import com.ucsal.academico.entity.Disciplina;
import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.MatrizCurricular;
import com.ucsal.academico.entity.MatrizDisciplina;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.CursoRepository;
import com.ucsal.academico.repository.DisciplinaRepository;
import com.ucsal.academico.repository.MatrizCurricularRepository;
import com.ucsal.academico.repository.MatrizDisciplinaRepository;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatrizServiceTest {

    @Mock
    private MatrizCurricularRepository matrizRepository;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @Mock
    private MatrizDisciplinaRepository matrizDisciplinaRepository;

    @InjectMocks
    private MatrizService matrizService;

    private Curso curso;
    private MatrizCurricular matriz;
    private MatrizCurricular matrizAtiva;

    @BeforeEach
    void setUp() {
        Ies ies = Ies.builder().id(1L).nome("UCSAL").build();
        Escola escola = Escola.builder()
                .id(1L).nome("Escola de Engenharia").status(StatusEnum.ATIVO).ies(ies)
                .dataCadastro(LocalDateTime.now()).build();

        curso = Curso.builder()
                .id(1L).sigla("ENG").descricao("Engenharia").escola(escola)
                .status(StatusEnum.ATIVO).dataCadastro(LocalDateTime.now()).build();

        matriz = MatrizCurricular.builder()
                .id(1L).nome("Matriz 2024.1").descricao("Descricao")
                .curso(curso).status(StatusEnum.ATIVO).dataCadastro(LocalDateTime.now()).build();

        matrizAtiva = MatrizCurricular.builder()
                .id(2L).nome("Matriz Anterior Ativa").descricao("Anterior")
                .curso(curso).status(StatusEnum.ATIVO).dataCadastro(LocalDateTime.now()).build();
    }

    @Test
    void findAll_returnsListOfMatrizResponse() {
        when(matrizRepository.findAll()).thenReturn(List.of(matriz));

        List<MatrizResponse> result = matrizService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).nome()).isEqualTo("Matriz 2024.1");
    }

    @Test
    void findAll_returnsEmptyList_whenNoMatrizes() {
        when(matrizRepository.findAll()).thenReturn(List.of());

        List<MatrizResponse> result = matrizService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsMatrizResponse_whenFound() {
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));

        MatrizResponse result = matrizService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.nome()).isEqualTo("Matriz 2024.1");
    }

    @Test
    void findById_throwsResponseStatusException_whenNotFound() {
        when(matrizRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matrizService.findById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_savesAndReturnsMatrizResponse() {
        MatrizRequest request = new MatrizRequest("Matriz 2024.1", "Desc", 1L, StatusEnum.ATIVO);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.findByCursoIdAndStatus(1L, StatusEnum.ATIVO)).thenReturn(Optional.empty());
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        MatrizResponse result = matrizService.create(request);

        assertThat(result).isNotNull();
        verify(matrizRepository, times(1)).save(any(MatrizCurricular.class));
    }

    @Test
    void create_desativaMatrizAnterior_quandoNovaMatrizEAtiva() {
        MatrizRequest request = new MatrizRequest("Matriz Nova", "Desc", 1L, StatusEnum.ATIVO);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.findByCursoIdAndStatus(1L, StatusEnum.ATIVO)).thenReturn(Optional.of(matrizAtiva));
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        matrizService.create(request);

        // matrizAtiva should have been set to INATIVO and saved
        assertThat(matrizAtiva.getStatus()).isEqualTo(StatusEnum.INATIVO);
        // save called at least twice: once for desativar and once for the new matriz
        verify(matrizRepository, atLeast(2)).save(any(MatrizCurricular.class));
    }

    @Test
    void update_ativarNovaMatriz_desativaAnterior_quandoJaExisteAtivaParaOCurso() {
        // matriz starts INATIVO, update sets it to ATIVO — should deactivate existing active
        MatrizCurricular matrizInativa = MatrizCurricular.builder()
                .id(3L).nome("Inativa").curso(curso).status(StatusEnum.INATIVO)
                .dataCadastro(LocalDateTime.now()).build();

        MatrizRequest request = new MatrizRequest("Inativa", "Desc", 1L, StatusEnum.ATIVO);
        when(matrizRepository.findById(3L)).thenReturn(Optional.of(matrizInativa));
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.findByCursoIdAndStatus(1L, StatusEnum.ATIVO)).thenReturn(Optional.of(matrizAtiva));
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matrizInativa);

        matrizService.update(3L, request);

        assertThat(matrizAtiva.getStatus()).isEqualTo(StatusEnum.INATIVO);
        verify(matrizRepository, atLeast(2)).save(any(MatrizCurricular.class));
    }

    @Test
    void delete_setsStatusInativo() {
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        matrizService.delete(1L);

        assertThat(matriz.getStatus()).isEqualTo(StatusEnum.INATIVO);
        verify(matrizRepository, times(1)).save(matriz);
    }

    @Test
    void delete_throwsResponseStatusException_whenNotFound() {
        when(matrizRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matrizService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_usaStatusAtivoPorPadrao_quandoStatusNull() {
        MatrizRequest request = new MatrizRequest("Matriz", "Desc", 1L, null);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.findByCursoIdAndStatus(1L, StatusEnum.ATIVO)).thenReturn(Optional.empty());
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        MatrizResponse result = matrizService.create(request);

        assertThat(result).isNotNull();
        // status nulo deve cair no ramo de desativação da matriz ativa
        verify(matrizRepository, times(1)).findByCursoIdAndStatus(1L, StatusEnum.ATIVO);
    }

    @Test
    void create_naoDesativaAnterior_quandoStatusInativo() {
        MatrizRequest request = new MatrizRequest("Matriz", "Desc", 1L, StatusEnum.INATIVO);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        matrizService.create(request);

        // status INATIVO não dispara desativação da matriz ativa anterior
        verify(matrizRepository, never()).findByCursoIdAndStatus(anyLong(), any(StatusEnum.class));
    }

    @Test
    void update_mantemStatusAtual_quandoStatusNull() {
        MatrizRequest request = new MatrizRequest("Matriz Editada", "Nova Desc", 1L, null);
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(matrizRepository.save(any(MatrizCurricular.class))).thenReturn(matriz);

        matrizService.update(1L, request);

        // matriz já estava ATIVA e status veio nulo: não deve reativar/desativar
        verify(matrizRepository, never()).findByCursoIdAndStatus(anyLong(), any(StatusEnum.class));
        assertThat(matriz.getStatus()).isEqualTo(StatusEnum.ATIVO);
    }

    @Test
    void addDisciplina_semPreRequisito_salvaVinculo() {
        Disciplina disciplina = Disciplina.builder().id(10L).build();
        MatrizDisciplinaRequest request = new MatrizDisciplinaRequest(10L, null);
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));
        when(disciplinaRepository.findById(10L)).thenReturn(Optional.of(disciplina));

        matrizService.addDisciplina(1L, request);

        verify(matrizDisciplinaRepository, times(1)).save(any(MatrizDisciplina.class));
    }

    @Test
    void addDisciplina_comPreRequisito_salvaVinculo() {
        Disciplina disciplina = Disciplina.builder().id(10L).build();
        Disciplina preRequisito = Disciplina.builder().id(20L).build();
        MatrizDisciplinaRequest request = new MatrizDisciplinaRequest(10L, 20L);
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));
        when(disciplinaRepository.findById(10L)).thenReturn(Optional.of(disciplina));
        when(disciplinaRepository.findById(20L)).thenReturn(Optional.of(preRequisito));

        matrizService.addDisciplina(1L, request);

        verify(matrizDisciplinaRepository, times(1)).save(any(MatrizDisciplina.class));
    }

    @Test
    void removeDisciplina_removeVinculo() {
        Disciplina disciplina = Disciplina.builder().id(10L).build();
        when(matrizRepository.findById(1L)).thenReturn(Optional.of(matriz));
        when(disciplinaRepository.findById(10L)).thenReturn(Optional.of(disciplina));

        matrizService.removeDisciplina(1L, 10L);

        verify(matrizDisciplinaRepository, times(1)).deleteByMatrizIdAndDisciplinaId(1L, 10L);
    }
}
