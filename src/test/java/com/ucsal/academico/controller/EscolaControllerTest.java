package com.ucsal.academico.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.academico.dto.EscolaRequest;
import com.ucsal.academico.dto.EscolaResponse;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.service.EscolaService;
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

@WebMvcTest(EscolaController.class)
@ActiveProfiles("test")
class EscolaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EscolaService escolaService;

    private EscolaResponse escolaResponse;
    private EscolaRequest escolaRequest;

    @BeforeEach
    void setUp() {
        IesResponse iesResponse = new IesResponse(1L, "UCSAL", "Rua Teste, 123", "71-3333-0000");
        escolaResponse = new EscolaResponse(1L, "Escola de Engenharia", "Prof. Teste",
                StatusEnum.ATIVO, iesResponse, LocalDateTime.now());
        escolaRequest = new EscolaRequest("Escola de Engenharia", "Prof. Teste", 1L, StatusEnum.ATIVO);
    }

    @Test
    void getAll_returns200WithList() throws Exception {
        when(escolaService.findAll()).thenReturn(List.of(escolaResponse));

        mockMvc.perform(get("/api/escolas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Escola de Engenharia"));
    }

    @Test
    void getAll_returns200WithEmptyList() throws Exception {
        when(escolaService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/escolas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(escolaService.findById(1L)).thenReturn(escolaResponse);

        mockMvc.perform(get("/api/escolas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Escola de Engenharia"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(escolaService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Escola não encontrada com id: 99"));

        mockMvc.perform(get("/api/escolas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_withValidRequest() throws Exception {
        when(escolaService.create(any(EscolaRequest.class))).thenReturn(escolaResponse);

        mockMvc.perform(post("/api/escolas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(escolaRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Escola de Engenharia"));
    }

    @Test
    void create_returns400_whenRequiredFieldMissing() throws Exception {
        EscolaRequest invalidRequest = new EscolaRequest("", "Prof. Teste", 1L, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/escolas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns400_whenIesIdIsNull() throws Exception {
        EscolaRequest invalidRequest = new EscolaRequest("Escola", "Prof.", null, StatusEnum.ATIVO);

        mockMvc.perform(post("/api/escolas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200_withValidRequest() throws Exception {
        when(escolaService.update(eq(1L), any(EscolaRequest.class))).thenReturn(escolaResponse);

        mockMvc.perform(put("/api/escolas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(escolaRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(escolaService).delete(1L);

        mockMvc.perform(delete("/api/escolas/1"))
                .andExpect(status().isNoContent());
    }
}
