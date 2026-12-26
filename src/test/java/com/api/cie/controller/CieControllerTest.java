package com.api.cie.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.api.cie.model.Cie;
import com.api.cie.repositories.CieRepository;

/** Recorre la aplicación completa, del endpoint a la base de datos en memoria. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CieControllerTest {

    private static final String URL = "/api/v1/cie-10";
    private static final String LISTA = URL + "/pagination";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CieRepository repository;

    @BeforeEach
    void cargarDatos() {
        repository.deleteAll();
        repository.saveAll(List.of(
                new Cie(null, "B351", "TIÑA DE LAS UÑAS", "INFECCIOSAS"),
                new Cie(null, "A000", "COLERA DEBIDO A VIBRIO CHOLERAE", "INFECCIOSAS"),
                new Cie(null, "A009", "COLERA, NO ESPECIFICADO", "INFECCIOSAS")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "A000", "a000" })
    @DisplayName("Obtiene un diagnóstico por clave sin distinguir mayúsculas")
    void obtienePorClave(String clave) throws Exception {
        mvc.perform(get(URL + "/{clave}", clave))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.clave").value("A000"))
                .andExpect(jsonPath("$.data.descripcion").value("COLERA DEBIDO A VIBRIO CHOLERAE"));
    }

    @Test
    @DisplayName("Una clave inexistente devuelve 404")
    void claveInexistente() throws Exception {
        mvc.perform(get(URL + "/ZZZ999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = { "colera", "cólera", "CÓLERA", " cólera ", "a00" })
    @DisplayName("Busca por descripción, con o sin tildes, y por inicio de clave")
    void busca(String texto) throws Exception {
        mvc.perform(get(LISTA).param("search", texto).param("orderBy", "clave").param("orderAsc", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data[*].clave", contains("A000", "A009")));
    }

    @Test
    @DisplayName("La búsqueda conserva la ñ")
    void buscaConEnie() throws Exception {
        mvc.perform(get(LISTA).param("search", "tiña"))
                .andExpect(jsonPath("$.data.data[*].clave", contains("B351")));
        mvc.perform(get(LISTA).param("search", "tina"))
                .andExpect(jsonPath("$.data.data", hasSize(0)));
    }

    @Test
    @DisplayName("Pagina y ordena los resultados")
    void pagina() throws Exception {
        mvc.perform(get(LISTA).param("pageNumber", "2").param("pageSize", "2")
                .param("orderBy", "clave").param("orderAsc", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNumber").value(2))
                .andExpect(jsonPath("$.data.totalNumberOfRecords").value(3))
                .andExpect(jsonPath("$.data.totalNumberOfPages").value(2))
                .andExpect(jsonPath("$.data.data[*].clave", contains("B351")));
    }

    @Test
    @DisplayName("Limita el tamaño de página a 100")
    void limitaTamanioDePagina() throws Exception {
        repository.saveAll(IntStream.range(0, 120)
                .mapToObj(i -> new Cie(null, "Z%03d".formatted(i), "PRUEBA", "PRUEBAS"))
                .toList());

        mvc.perform(get(LISTA).param("pageSize", "1000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageSize").value(100))
                .andExpect(jsonPath("$.data.data", hasSize(100)));
    }

    @Test
    @DisplayName("Parámetros no válidos devuelven 400")
    void parametrosNoValidos() throws Exception {
        mvc.perform(get(LISTA).param("orderBy", "noexiste")).andExpect(status().isBadRequest());
        mvc.perform(get(LISTA).param("pageNumber", "abc")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Ruta inexistente devuelve 404 y método no permitido, 405")
    void rutaYMetodoNoValidos() throws Exception {
        mvc.perform(get("/api/v1/nada")).andExpect(status().isNotFound());
        mvc.perform(post(LISTA)).andExpect(status().isMethodNotAllowed());
    }

}
