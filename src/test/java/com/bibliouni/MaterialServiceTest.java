package com.bibliouni;

import com.bibliouni.repositorio.MaterialRepository;
import com.bibliouni.repositorio.PrestamoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class MaterialServiceTest {

    @MockBean
    private MaterialRepository materialRepository;

    @MockBean
    private PrestamoRepository prestamoRepository;

    @Test
    void contextLoads() {
        // Verifica que el contexto de Spring cargue correctamente
    }
}