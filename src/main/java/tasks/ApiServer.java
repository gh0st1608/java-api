package tasks;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

/** Conecta la API con el servidor HTTP del JDK. */
public final class ApiServer {
    private static final int MAX_BODY_BYTES = 10 * 1024;

    private final ObjectMapper json = new ObjectMapper();
    private final Api api;

    private ApiServer(Api api) {
        this.api = api;
    }

    public static HttpServer start(int port, TaskStore store) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", new ApiServer(new Api(store))::handle);
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = start(port, new TaskStore());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(1)));
        System.out.println("java-api escuchando en el puerto " + port);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            byte[] body = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
            send(exchange, body.length > MAX_BODY_BYTES
                ? new Api.Response(413, Map.of("error", "cuerpo demasiado grande"))
                : respond(exchange, new String(body, StandardCharsets.UTF_8)));
        }
    }

    private Api.Response respond(HttpExchange exchange, String body) {
        try {
            return api.handle(exchange.getRequestMethod(), exchange.getRequestURI().getPath(), body);
        } catch (RuntimeException e) {
            // El detalle queda en el log; al cliente solo se le dice que hubo un error.
            System.getLogger(ApiServer.class.getName()).log(System.Logger.Level.ERROR, "error interno", e);
            return new Api.Response(500, Map.of("error", "error interno"));
        }
    }

    private void send(HttpExchange exchange, Api.Response response) throws IOException {
        byte[] body = json.writeValueAsBytes(response.body());
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        if (!response.allow().isEmpty()) {
            exchange.getResponseHeaders().set("Allow", String.join(", ", response.allow()));
        }
        exchange.sendResponseHeaders(response.status(), body.length);
        exchange.getResponseBody().write(body);
    }
}
