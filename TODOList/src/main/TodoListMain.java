package main;

import javax.swing.SwingUtilities;

import main.todo.TodoRepository;
import main.todo.TodoService;
import main.todo.ui.TodoApp;

public class TodoListMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TodoRepository repository = new TodoRepository("todos.txt");
            TodoService service = new TodoService(repository);
            new TodoApp(service).setVisible(true);
        });
    }
}