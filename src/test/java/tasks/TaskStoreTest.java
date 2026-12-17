package tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class TaskStoreTest {
    private final TaskStore store = new TaskStore();

    @Test
    void createsPendingTasksWithTrimmedTitle() {
        Task task = store.create("  probar el CI  ");
        assertEquals("probar el CI", task.title());
        assertEquals(List.of(task), store.list());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsEmptyTitles(String title) {
        assertThrows(IllegalArgumentException.class, () -> store.create(title));
        assertTrue(store.list().isEmpty());
    }

    @Test
    void limitsTitleLength() {
        store.create("a".repeat(TaskStore.MAX_TITLE_LENGTH));
        assertThrows(IllegalArgumentException.class, () -> store.create("a".repeat(TaskStore.MAX_TITLE_LENGTH + 1)));
    }

    @Test
    void completesExistingTasks() {
        Task task = store.create("piloto");
        assertTrue(store.complete(task.id()).orElseThrow().done());
        assertTrue(store.list().getFirst().done());
        assertTrue(store.complete("nada").isEmpty());
    }
}
