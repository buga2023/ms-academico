package com.ucsal.academico.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.academico.dto.MatrizDisciplinaRequest;
import com.ucsal.academico.dto.MatrizRequest;
import com.ucsal.academico.dto.MatrizResponse;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.service.MatrizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MatrizController.class)
@ActiveProfiles("test")
class MatrizControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MatrizService matrizService;

    private MatrizResponse matrizResponse;
    private MatrizRequest matrizRequest;

    @BeforeEach
    void setUp() {
        matrizResponse = new MatrizResponse(1L, "Matriz 2024.1", "Descricao",
                1L, "ENG", StatusEnum.ATIVO, LocalDateTime.now());
        matrizRequest = new MatrizRequest("Matriz 2024.1", "Descricao", 1L, StatusEnum.ATIVO);
    }

    @Test
    void getAll_returns200WithList() throws Exception {
        when(matrizService.findAll()).thenReturn(List.of(matrizResponse));

        mockMvc.perform(get("/api/matrizes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Matriz 2024.1"));
    }

    @Test
    void getAll_returns200WithEmptyList() throws Exception {
        when(matrizService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/matrizes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(matrizService.findById(1L)).thenReturn(matrizResponse);

        mockMvc.perform(get("/api/matrizes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Matriz 2024.1"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(matrizService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Matriz não encontrada com id: 99"));

        mockMvc.perform(get("/api/matrizes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_withValidRequest() throws Exception {
        when(matrizService.create(any(MatrizRequest.class))).thenReturn(matrizResponse);

        mockMvc.perform(post("/api/matrizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(matrizRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Matriz 2024.1"));
    }

    @Test
    void create_returns400_whenNomeIsBlank() throws Exception {
        MatrizRequest invalidRequest = new MatrizRequest("", "Desc", 1L, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/matrizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns400_whenCursoIdIsNull() throws Exception {
        MatrizRequest invalidRequest = new MatrizRequest("Matriz", "Desc", null, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/matrizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200_withValidRequest() throws Exception {
        when(matrizService.update(eq(1L), any(MatrizRequest.class))).thenReturn(matrizResponse);

        mockMvc.perform(put("/api/matrizes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(matrizRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(matrizService).delete(1L);

        mockMvc.perform(delete("/api/matrizes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void addDisciplina_returns201() throws Exception {
        MatrizDisciplinaRequest request = new MatrizDisciplinaRequest(10L, null);
        doNothing().when(matrizService).addDisciplina(eq(1L), any(MatrizDisciplinaRequest.class));

        mockMvc.perform(post("/api/matrizes/1/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void addDisciplina_returns400_whenDisciplinaIdIsNull() throws Exception {
        MatrizDisciplinaRequest invalidRequest = new MatrizDisciplinaRequest(null, null);

        mockMvc.perform(post("/api/matrizes/1/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeDisciplina_returns204() throws Exception {
        doNothing().when(matrizService).removeDisciplina(1L, 10L);

        mockMvc.perform(delete("/api/matrizes/1/disciplinas/10"))
                .andExpect(status().isNoContent());
    }
}
