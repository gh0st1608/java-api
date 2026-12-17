package tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ApiTest {
    private final Api api = new Api(new TaskStore());

    @Test
    void reportsHealth() {
        assertEquals(new Api.Response(200, Map.of("status", "ok")), api.handle("GET", "/health", ""));
    }

    @Test
    void createsCompletesAndListsTasks() {
        Api.Response created = api.handle("POST", "/tasks", "{\"title\": \"piloto\"}");
        assertEquals(201, created.status());
        Task task = (Task) created.body();

        assertEquals(200, api.handle("POST", "/tasks/" + task.id() + "/complete", "").status());
        assertEquals(List.of(task.complete()), api.handle("GET", "/tasks", "").body());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "POST   | /tasks               | {              | 400",
        "POST   | /tasks               | {}             | 400",
        "POST   | /tasks               | {\"title\": 1} | 400",
        "POST   | /tasks/nada/complete | {}             | 404",
        "GET    | /nada                | {}             | 404",
        "POST   | /health              | {}             | 405",
        "DELETE | /tasks               | {}             | 405",
        "GET    | /tasks/nada/complete | {}             | 405",
    })
    void rejectsInvalidRequests(String method, String path, String body, int status) {
        assertEquals(status, api.handle(method, path, body).status());
    }
}
