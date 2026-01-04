package main.todo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TodoService {

    private final TodoRepository repository;
    private final List<TodoItem> todos = new ArrayList<>();

    public TodoService(TodoRepository repository) {
        this.repository = repository;
        load();
    }

    private void load() {
        for (TodoItem item : repository.load()) {
            if (!exists(item.getName())) {
                todos.add(item);
            }
        }
    }

    public List<TodoItem> getAll() {
        return new ArrayList<>(todos);
    }

    public void add(String name, LocalDate dueDate) {
        String normalized = name.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Todo name cannot be empty.");
        }

        if (exists(normalized)) {
            throw new IllegalStateException("Todo already exists.");
        }

        if (dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date cannot be in the past.");
        }

        todos.add(new TodoItem(normalized, false, dueDate));
        save();
    }

    public void toggle(String name) {
        TodoItem item = findByName(name);
        item.toggleCompleted();
        save();
    }

    public void delete(String name) {
        TodoItem item = findByName(name);
        todos.remove(item);
        save();
    }

    private boolean exists(String name) {
        return todos.stream()
                .anyMatch(t -> t.getName().equalsIgnoreCase(name));
    }

    private TodoItem findByName(String name) {
        return todos.stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow();
    }

    private void save() {
        repository.save(todos);
    }
}

