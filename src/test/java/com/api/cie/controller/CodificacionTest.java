package com.api.cie.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;

/** Usa el servidor real porque es Tomcat, y no MockMvc, quien decodifica la URL. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CodificacionTest {

    @Value("${local.server.port}")
    private int port;

    @ParameterizedTest
    @CsvSource({ "c%C3%B3lera, 200", "c%F3lera, 400" })
    @DisplayName("Acepta UTF-8 y responde 400 si el texto está mal codificado")
    void codificacion(String texto, int estado) throws Exception {
        URI uri = URI.create("http://localhost:" + port + "/api/v1/cie-10/pagination?search=" + texto);
        try (HttpClient client = HttpClient.newHttpClient()) {
            assertEquals(estado, client.send(HttpRequest.newBuilder(uri).build(), BodyHandlers.ofString()).statusCode());
        }
    }

}
