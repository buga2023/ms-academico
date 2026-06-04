package com.ucsal.academico.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.academico.dto.IesRequest;
import com.ucsal.academico.dto.IesResponse;
import com.ucsal.academico.service.IesService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IesController.class)
@ActiveProfiles("test")
class IesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IesService iesService;

    private IesResponse iesResponse;
    private IesRequest iesRequest;

    @BeforeEach
    void setUp() {
        iesResponse = new IesResponse(1L, "UCSAL", "Rua das Flores, 100", "71-3333-0000");
        iesRequest = new IesRequest("UCSAL", "Rua das Flores, 100", "71-3333-0000");
    }

    @Test
    void getAll_returns200WithList() throws Exception {
        when(iesService.findAll()).thenReturn(List.of(iesResponse));

        mockMvc.perform(get("/api/ies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("UCSAL"));
    }

    @Test
    void getAll_returns200WithEmptyList() throws Exception {
        when(iesService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/ies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getById_returns200_whenFound() throws Exception {
        when(iesService.findById(1L)).thenReturn(iesResponse);

        mockMvc.perform(get("/api/ies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("UCSAL"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(iesService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "IES não encontrada com id: 99"));

        mockMvc.perform(get("/api/ies/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201_withValidRequest() throws Exception {
        when(iesService.create(any(IesRequest.class))).thenReturn(iesResponse);

        mockMvc.perform(post("/api/ies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(iesRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("UCSAL"));
    }

    @Test
    void create_returns400_whenNomeIsBlank() throws Exception {
        IesRequest invalidRequest = new IesRequest("", "Rua das Flores, 100", "71-3333-0000");

        mockMvc.perform(post("/api/ies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200_withValidRequest() throws Exception {
        when(iesService.update(eq(1L), any(IesRequest.class))).thenReturn(iesResponse);

        mockMvc.perform(put("/api/ies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(iesRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(iesService).delete(1L);

        mockMvc.perform(delete("/api/ies/1"))
                .andExpect(status().isNoContent());
    }
}
