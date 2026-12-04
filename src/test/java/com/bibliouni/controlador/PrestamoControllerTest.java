package com.bibliouni.controlador;

import com.bibliouni.modelo.Prestamo;
import com.bibliouni.servicio.PrestamoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PrestamoController.class)
class PrestamoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PrestamoService prestamoService;

    @Test
    void deberiaListarPrestamosConEstado200YJson() throws Exception {
        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void deberiaObtenerPrestamoInexistenteConEstado404() throws Exception {
        mockMvc.perform(get("/api/prestamos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deberiaRegistrarPrestamoConEstado201() throws Exception {
        Prestamo solicitud = new Prestamo(null, 1L, 5L);
        Prestamo registrado = new Prestamo(100L, 1L, 5L);
        when(prestamoService.registrarPrestamo(1L, 5L)).thenReturn(registrado);

        mockMvc.perform(post("/api/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitud)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.materialId").value(5));
    }

    @Test
    void deberiaEliminarPrestamoInexistenteConEstado404() throws Exception {
        mockMvc.perform(delete("/api/prestamos/999"))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, 201",
            "2, 4, 202",
            "3, 6, 203"
    })
    void deberiaRegistrarPrestamosConCsvSource(long usuarioId, long materialId, long idEsperado) throws Exception {
        Prestamo solicitud = new Prestamo(null, usuarioId, materialId);
        Prestamo registrado = new Prestamo(idEsperado, usuarioId, materialId);
        when(prestamoService.registrarPrestamo(usuarioId, materialId)).thenReturn(registrado);

        mockMvc.perform(post("/api/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitud)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(idEsperado))
                .andExpect(jsonPath("$.usuarioId").value(usuarioId))
                .andExpect(jsonPath("$.materialId").value(materialId));
    }
}