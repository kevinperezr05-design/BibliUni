package com.bibliouni.controlador;

import com.bibliouni.modelo.Material;
import com.bibliouni.servicio.MaterialService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MaterialController.class)
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MaterialService materialService;

    @Test
    void deberiaListarMaterialesConEstado200YJson() throws Exception {
        mockMvc.perform(get("/api/materiales"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void deberiaObtenerMaterialPorIdConEstado200() throws Exception {
        Material material = new Material(1L, "Clean Code", true);
        when(materialService.buscarPorId(1L)).thenReturn(Optional.of(material));

        mockMvc.perform(get("/api/materiales/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    void deberiaCrearMaterialConEstado201() throws Exception {
        Material entrada = new Material(null, "Domain-Driven Design", true);
        Material guardado = new Material(10L, "Domain-Driven Design", true);
        when(materialService.crearMaterial(any(Material.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrada)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.titulo").value("Domain-Driven Design"))
                .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    void deberiaEliminarMaterialExistenteConEstado204() throws Exception {
        when(materialService.buscarPorId(1L)).thenReturn(Optional.of(new Material(1L, "Libro", true)));

        mockMvc.perform(delete("/api/materiales/1"))
                .andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, 0L, 999L})
    void deberiaRetornar404ParaIdsInexistentesEnMaterial(long id) throws Exception {
        when(materialService.buscarPorId(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/materiales/" + id))
                .andExpect(status().isNotFound());
    }
}