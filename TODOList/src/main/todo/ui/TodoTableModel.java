package main.todo.ui;

import javax.swing.table.AbstractTableModel;

import main.todo.TodoItem;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class TodoTableModel extends AbstractTableModel {

    private final String[] columns = {"Name", "Due Date", "Completed"};
    private List<TodoItem> data;

    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;

    public TodoTableModel(List<TodoItem> data) {
        this.data = data;
    }

    public void setData(List<TodoItem> data) {
        this.data = data;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int col) {
        TodoItem item = data.get(row);
        return switch (col) {
            case 0 -> item.getName();
            case 1 -> item.getDueDate().format(formatter);
            case 2 -> item.isCompleted();
            default -> null;
        };
    }

    @Override
    public Class<?> getColumnClass(int col) {
        return col == 2 ? Boolean.class : String.class;
    }
}
