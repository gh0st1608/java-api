package tasks;

public record Task(String id, String title, boolean done) {
    Task complete() {
        return new Task(id, title, true);
    }
}
