package tasks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Rutas de la API, sin depender del servidor HTTP. */
public class Api {
    private static final Pattern COMPLETE = Pattern.compile("/tasks/([^/]+)/complete");

    private final ObjectMapper json = new ObjectMapper();
    private final TaskStore store;

    public Api(TaskStore store) {
        this.store = store;
    }

    /** {@code allow} son los métodos admitidos; solo se rellena en las respuestas 405. */
    public record Response(int status, Object body, List<String> allow) {
        Response(int status, Object body) {
            this(status, body, List.of());
        }
    }

    public Response handle(String method, String path, String body) {
        if (path.equals("/health")) {
            return method.equals("GET") ? new Response(200, Map.of("status", "ok")) : notAllowed("GET");
        }
        if (path.equals("/tasks")) {
            return switch (method) {
                case "GET" -> new Response(200, store.list());
                case "POST" -> create(body);
                default -> notAllowed("GET", "POST");
            };
        }
        Matcher complete = COMPLETE.matcher(path);
        if (complete.matches()) {
            return method.equals("POST") ? complete(complete.group(1)) : notAllowed("POST");
        }
        return error(404, "ruta no encontrada");
    }

    private Response create(String body) {
        try {
            JsonNode title = json.readTree(body).path("title");
            return new Response(201, store.create(title.isTextual() ? title.textValue() : null));
        } catch (JsonProcessingException e) {
            return error(400, "el cuerpo no es JSON válido");
        } catch (IllegalArgumentException e) {
            return error(400, e.getMessage());
        }
    }

    private Response complete(String id) {
        return store.complete(id)
            .map(task -> new Response(200, task))
            .orElseGet(() -> error(404, "la tarea no existe"));
    }

    private static Response notAllowed(String... methods) {
        return new Response(405, Map.of("error", "método no permitido"), List.of(methods));
    }

    private static Response error(int status, String message) {
        return new Response(status, Map.of("error", message));
    }
}
