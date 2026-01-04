package main.todo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TodoRepository {

    private final File file;

    public TodoRepository(String fileName) {
        this.file = new File(fileName);
    }

    public List<TodoItem> load() {
        List<TodoItem> todos = new ArrayList<>();

        if (!file.exists()) {
            return todos;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                todos.add(TodoItem.fromCsv(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return todos;
    }

    public void save(List<TodoItem> todos) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (TodoItem todo : todos) {
                writer.println(todo.toCsv());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

