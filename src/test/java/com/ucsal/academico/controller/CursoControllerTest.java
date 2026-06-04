package com.ucsal.academico.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.academico.dto.CursoRequest;
import com.ucsal.academico.dto.CursoResponse;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.service.CursoService;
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

@WebMvcTest(CursoController.class)
@ActiveProfiles("test")
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CursoService cursoService;

    private CursoResponse cursoResponse;
    private CursoRequest cursoRequest;

    @BeforeEach
    void setUp() {
        cursoResponse = new CursoResponse(1L, "ENG", "Engenharia de Software", "NOTURNO",
                "Prof. Coord", 1L, "Escola de Engenharia", StatusEnum.ATIVO, LocalDateTime.now());
        cursoRequest = new CursoRequest("ENG", "Engenharia de Software", "NOTURNO", "Prof. Coord", 1L, StatusEnum.ATIVO);
    }

    @Test
    void getAll_returns200WithList() throws Exception {
        when(cursoService.findAll()).thenReturn(List.of(cursoResponse));

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sigla").value("ENG"));
    }

    @Test
    void getAll_returns200WithEmptyList() throws Exception {
        when(cursoService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(cursoService.findById(1L)).thenReturn(cursoResponse);

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sigla").value("ENG"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(cursoService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado com id: 99"));

        mockMvc.perform(get("/api/cursos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_withValidRequest() throws Exception {
        when(cursoService.create(any(CursoRequest.class))).thenReturn(cursoResponse);

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cursoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sigla").value("ENG"));
    }

    @Test
    void create_returns400_whenSiglaIsBlank() throws Exception {
        CursoRequest invalidRequest = new CursoRequest("", "Engenharia", "NOTURNO", "Prof.", 1L, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns400_whenEscolaIdIsNull() throws Exception {
        CursoRequest invalidRequest = new CursoRequest("ENG", "Engenharia", "NOTURNO", "Prof.", null, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200_withValidRequest() throws Exception {
        when(cursoService.update(eq(1L), any(CursoRequest.class))).thenReturn(cursoResponse);

        mockMvc.perform(put("/api/cursos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cursoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(cursoService).delete(1L);

        mockMvc.perform(delete("/api/cursos/1"))
                .andExpect(status().isNoContent());
    }
}
