package main.todo;

import java.time.LocalDate;

public class TodoItem {

    private final String name;
    private boolean completed;
    private final LocalDate dueDate;

    public TodoItem(String name, boolean completed, LocalDate dueDate) {
        this.name = name;
        this.completed = completed;
        this.dueDate = dueDate;
    }

    public String getName() {
        return name;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void toggleCompleted() {
        this.completed = !this.completed;
    }

    // CSV: name,completed,yyyy-MM-dd
    public String toCsv() {
        return name + "," + completed + "," + dueDate;
    }

    public static TodoItem fromCsv(String line) {
        String[] parts = line.split(",", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid CSV line: " + line);
        }
        return new TodoItem(
                parts[0],
                Boolean.parseBoolean(parts[1]),
                LocalDate.parse(parts[2])
        );
    }
}
