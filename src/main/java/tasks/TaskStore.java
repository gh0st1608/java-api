package tasks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Almacén en memoria: los datos se pierden al reiniciar el proceso. */
public class TaskStore {
    static final int MAX_TITLE_LENGTH = 120;

    private final Map<String, Task> tasks = Collections.synchronizedMap(new LinkedHashMap<>());

    public List<Task> list() {
        synchronized (tasks) {
            return new ArrayList<>(tasks.values());
        }
    }

    public Task create(String title) {
        String trimmed = title == null ? "" : title.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("title es obligatorio y debe ser un texto no vacío");
        }
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("title admite como máximo " + MAX_TITLE_LENGTH + " caracteres");
        }
        Task task = new Task(UUID.randomUUID().toString(), trimmed, false);
        tasks.put(task.id(), task);
        return task;
    }

    public Optional<Task> complete(String id) {
        return Optional.ofNullable(tasks.computeIfPresent(id, (key, task) -> task.complete()));
    }
}
