package com.ucsal.academico.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.academico.dto.DisciplinaRequest;
import com.ucsal.academico.dto.DisciplinaResponse;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.service.DisciplinaService;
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

@WebMvcTest(DisciplinaController.class)
@ActiveProfiles("test")
class DisciplinaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DisciplinaService disciplinaService;

    private DisciplinaResponse disciplinaResponse;
    private DisciplinaRequest disciplinaRequest;

    @BeforeEach
    void setUp() {
        disciplinaResponse = new DisciplinaResponse(1L, "MAT01", "Matemática I",
                60, 1L, "Escola de Engenharia", StatusEnum.ATIVO, LocalDateTime.now());
        disciplinaRequest = new DisciplinaRequest("MAT01", "Matemática I", 60, 1L, StatusEnum.ATIVO);
    }

    @Test
    void getAll_returns200WithList() throws Exception {
        when(disciplinaService.findAll()).thenReturn(List.of(disciplinaResponse));

        mockMvc.perform(get("/api/disciplinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sigla").value("MAT01"));
    }

    @Test
    void getAll_returns200WithEmptyList() throws Exception {
        when(disciplinaService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/disciplinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(disciplinaService.findById(1L)).thenReturn(disciplinaResponse);

        mockMvc.perform(get("/api/disciplinas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sigla").value("MAT01"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(disciplinaService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada com id: 99"));

        mockMvc.perform(get("/api/disciplinas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_withValidRequest() throws Exception {
        when(disciplinaService.create(any(DisciplinaRequest.class))).thenReturn(disciplinaResponse);

        mockMvc.perform(post("/api/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disciplinaRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sigla").value("MAT01"));
    }

    @Test
    void create_returns400_whenSiglaIsBlank() throws Exception {
        DisciplinaRequest invalidRequest = new DisciplinaRequest("", "Matemática I", 60, 1L, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns400_whenEscolaIdIsNull() throws Exception {
        DisciplinaRequest invalidRequest = new DisciplinaRequest("MAT01", "Matemática I", 60, null, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200_withValidRequest() throws Exception {
        when(disciplinaService.update(eq(1L), any(DisciplinaRequest.class))).thenReturn(disciplinaResponse);

        mockMvc.perform(put("/api/disciplinas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disciplinaRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(disciplinaService).delete(1L);

        mockMvc.perform(delete("/api/disciplinas/1"))
                .andExpect(status().isNoContent());
    }
}
