package com.devai.llm.ollama;

import com.devai.llm.LanguageModelException;
import com.devai.llm.LanguageModelRequest;
import com.devai.llm.LanguageModelResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests d'intégration HTTP du client direct Ollama avec un faux serveur local.
 */
class OllamaLanguageModelClientTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldCallOllamaChatApiAndReturnStructuredContent() throws Exception {
        // Le serveur capture la requête et renvoie une décision JSON dans message.content.
        AtomicReference<String> capturedBody = new AtomicReference<>();
        server = startServer(200, exchange -> {
            capturedBody.set(new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            ));
            return "{\"model\":\"qwen3:4b-instruct\",\"message\":{\"role\":\"assistant\",\"content\":\"{\\\"type\\\":\\\"COMPLETE\\\",\\\"rationale\\\":\\\"Terminé\\\"}\"}}";
        });
        OllamaLanguageModelClient client = clientFor(server);

        LanguageModelResponse response = client.generateDecision(
                new LanguageModelRequest("Système", "Contexte")
        );

        assertTrue(response.content().contains("COMPLETE"));
        assertEquals("qwen3:4b-instruct", response.model());
        assertTrue(capturedBody.get().contains("\"stream\":false"));
        assertTrue(capturedBody.get().contains("\"format\":\"json\""));
    }

    @Test
    void shouldRejectHttpError() throws Exception {
        // Une erreur HTTP Ollama doit devenir une exception fonctionnelle stable.
        server = startServer(503, exchange -> "indisponible");

        assertThrows(
                LanguageModelException.class,
                () -> clientFor(server).generateDecision(
                        new LanguageModelRequest("Système", "Contexte")
                )
        );
    }

    @Test
    void shouldRejectEmptyOllamaContent() throws Exception {
        // Une réponse HTTP valide mais vide ne doit produire aucune décision.
        server = startServer(
                200,
                exchange -> "{\"model\":\"qwen3:4b-instruct\",\"message\":{\"role\":\"assistant\",\"content\":\"\"}}"
        );

        assertThrows(
                LanguageModelException.class,
                () -> clientFor(server).generateDecision(
                        new LanguageModelRequest("Système", "Contexte")
                )
        );
    }

    private OllamaLanguageModelClient clientFor(HttpServer httpServer) {
        URI baseUri = URI.create(
                "http://localhost:" + httpServer.getAddress().getPort()
        );
        return new OllamaLanguageModelClient(
                HttpClient.newHttpClient(),
                new ObjectMapper(),
                new OllamaConfiguration(
                        baseUri,
                        "qwen3:4b-instruct",
                        Duration.ofSeconds(5)
                )
        );
    }

    private HttpServer startServer(
            int status,
            ResponseFactory responseFactory
    ) throws IOException {
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(0), 0);
        httpServer.createContext("/api/chat", exchange -> {
            byte[] response = responseFactory.create(exchange).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        httpServer.start();
        return httpServer;
    }

    @FunctionalInterface
    private interface ResponseFactory {
        String create(com.sun.net.httpserver.HttpExchange exchange) throws IOException;
    }
}
