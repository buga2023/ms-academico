package com.ucsal.academico.service;

import com.ucsal.academico.dto.IesRequest;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.repository.EscolaRepository;
import com.ucsal.academico.repository.IesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IesServiceTest {

    @Mock
    private IesRepository iesRepository;

    @Mock
    private EscolaRepository escolaRepository;

    @InjectMocks
    private IesService iesService;

    private Ies ies;

    @BeforeEach
    void setUp() {
        ies = Ies.builder()
                .id(1L)
                .nome("UCSAL")
                .endereco("Rua das Flores, 100")
                .telefone("71-3333-0000")
                .build();
    }

    @Test
    void findAll_returnsListOfIesResponse() {
        when(iesRepository.findAll()).thenReturn(List.of(ies));

        List<IesResponse> result = iesService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).nome()).isEqualTo("UCSAL");
    }

    @Test
    void findAll_returnsEmptyList_whenNoIes() {
        when(iesRepository.findAll()).thenReturn(List.of());

        List<IesResponse> result = iesService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsIesResponse_whenFound() {
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));

        IesResponse result = iesService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.nome()).isEqualTo("UCSAL");
    }

    @Test
    void findById_throwsResponseStatusException_whenNotFound() {
        when(iesRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> iesService.findById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_savesAndReturnsIesResponse() {
        IesRequest request = new IesRequest("UCSAL", "Rua das Flores, 100", "71-3333-0000");
        when(iesRepository.existsByNome("UCSAL")).thenReturn(false);
        when(iesRepository.save(any(Ies.class))).thenReturn(ies);

        IesResponse result = iesService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.nome()).isEqualTo("UCSAL");
        verify(iesRepository, times(1)).save(any(Ies.class));
    }

    @Test
    void create_throwsConflict_whenNomeAlreadyExists() {
        IesRequest request = new IesRequest("UCSAL", "Rua das Flores, 100", "71-3333-0000");
        when(iesRepository.existsByNome("UCSAL")).thenReturn(true);

        assertThatThrownBy(() -> iesService.create(request))
                .isInstanceOf(ResponseStatusException.class);

        verify(iesRepository, never()).save(any(Ies.class));
    }

    @Test
    void update_updatesAndReturnsIesResponse() {
        IesRequest request = new IesRequest("UCSAL Atualizada", "Nova Rua, 200", "71-4444-0000");
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(iesRepository.save(any(Ies.class))).thenReturn(ies);

        IesResponse result = iesService.update(1L, request);

        assertThat(result).isNotNull();
        verify(iesRepository, times(1)).save(any(Ies.class));
    }

    @Test
    void update_throwsResponseStatusException_whenNotFound() {
        IesRequest request = new IesRequest("UCSAL", "Rua", "71-0000");
        when(iesRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> iesService.update(99L, request))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void delete_deletesIes_whenFound() {
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(escolaRepository.existsByIesId(1L)).thenReturn(false);
        doNothing().when(iesRepository).delete(ies);

        iesService.delete(1L);

        verify(iesRepository, times(1)).delete(ies);
    }

    @Test
    void delete_throwsConflict_whenEscolasVinculadas() {
        when(iesRepository.findById(1L)).thenReturn(Optional.of(ies));
        when(escolaRepository.existsByIesId(1L)).thenReturn(true);

        assertThatThrownBy(() -> iesService.delete(1L))
                .isInstanceOf(ResponseStatusException.class);

        verify(iesRepository, never()).delete(any(Ies.class));
    }

    @Test
    void delete_throwsResponseStatusException_whenNotFound() {
        when(iesRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> iesService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
