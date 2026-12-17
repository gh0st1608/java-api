package tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Pruebas contra el servidor HTTP real. */
class ApiServerIT {
    private HttpServer server;

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void createsAndListsTasks() throws Exception {
        start(new TaskStore());
        HttpResponse<String> created = send("POST", "/tasks", "{\"title\": \"integración\"}");
        assertEquals(201, created.statusCode());
        assertEquals("application/json; charset=utf-8", created.headers().firstValue("content-type").orElseThrow());
        assertEquals("[" + created.body() + "]", send("GET", "/tasks?orden=x", "").body());
    }

    @Test
    void rejectsLargeBodies() throws Exception {
        start(new TaskStore());
        assertEquals(413, send("POST", "/tasks", "a".repeat(20_000)).statusCode());
    }

    @Test
    void listsAllowedMethods() throws Exception {
        start(new TaskStore());
        HttpResponse<String> response = send("DELETE", "/tasks", "");
        assertEquals(405, response.statusCode());
        assertEquals("GET, POST", response.headers().firstValue("allow").orElseThrow());
    }

    @Test
    void hidesInternalErrors() throws Exception {
        start(new TaskStore() {
            @Override
            public List<Task> list() {
                throw new IllegalStateException("detalle privado");
            }
        });
        HttpResponse<String> response = send("GET", "/tasks", "");
        assertEquals(500, response.statusCode());
        assertFalse(response.body().contains("privado"));
        assertTrue(response.body().contains("error interno"));
    }

    private void start(TaskStore store) throws IOException {
        server = ApiServer.start(0, store);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        URI uri = URI.create("http://localhost:" + server.getAddress().getPort() + path);
        HttpRequest request = HttpRequest.newBuilder(uri)
            .method(method, HttpRequest.BodyPublishers.ofString(body))
            .build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
