package main.todo.ui;

import org.jdatepicker.impl.*;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;

import main.todo.TodoItem;
import main.todo.TodoService;
import main.todo.utils.DateLabelFormatter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Properties;
import java.util.List;

public class TodoApp extends JFrame {

   
    private final TodoService service;

   
    private final TodoTableModel tableModel;
    private JTable table;
    private TableColumn dueDateColumn;
    private TableColumn completedColumn;

    // Input fields
    private final JTextField nameField = new JTextField();
    private final JDatePickerImpl datePicker;


    private final JCheckBox showDueDateCheckBox = new JCheckBox("Show Due Date", true);
    private final JCheckBox showCompletedCheckBox = new JCheckBox("Show Completed", true);
    
    private final JRadioButton sortByName = new JRadioButton("Name", true);
    private final JRadioButton sortByDueDate = new JRadioButton("Due Date");
    private final JRadioButton sortByCompleted = new JRadioButton("Completed");

    public TodoApp(TodoService service) {
        this.service = service;

        setTitle("Mila Andjelkovic MIT17/25");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

     
        datePicker = createDatePicker();

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        topPanel.add(createInputPanel(), BorderLayout.NORTH);
        topPanel.add(createCheckboxPanel(), BorderLayout.CENTER);
        topPanel.add(createSortPanel(), BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

    
        tableModel = new TodoTableModel(service.getAll());
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

     
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Boolean.class, renderer);

     
        dueDateColumn = table.getColumnModel().getColumn(1);
        completedColumn = table.getColumnModel().getColumn(2);

        add(new JScrollPane(table), BorderLayout.CENTER);

  
        add(createButtonPanel(), BorderLayout.SOUTH);

    
        showDueDateCheckBox.addActionListener(e ->
                toggleColumn(table, dueDateColumn, showDueDateCheckBox.isSelected()));
        showCompletedCheckBox.addActionListener(e ->
                toggleColumn(table, completedColumn, showCompletedCheckBox.isSelected()));
    }

 
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addTodo());

        panel.add(nameField);
        panel.add(datePicker);
        panel.add(addButton);
        return panel;
    }

   
    private JPanel createCheckboxPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.add(showDueDateCheckBox);
        panel.add(showCompletedCheckBox);
        return panel;
    }

   
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton toggleButton = new JButton("Toggle Done");
        JButton deleteButton = new JButton("Delete");

        toggleButton.addActionListener(e -> toggleSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        panel.add(toggleButton);
        panel.add(deleteButton);
        return panel;
    }


    private JDatePickerImpl createDatePicker() {
        UtilDateModel model = new UtilDateModel();
        model.setSelected(true);

        Properties props = new Properties();
        props.put("text.today", "Today");
        props.put("text.month", "Month");
        props.put("text.year", "Year");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, props);
        return new JDatePickerImpl(datePanel, new DateLabelFormatter());
    }
    
    private JPanel createSortPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        ButtonGroup group = new ButtonGroup();
        group.add(sortByName);
        group.add(sortByDueDate);
        group.add(sortByCompleted);

        panel.add(new JLabel("Sort by:"));
        panel.add(sortByName);
        panel.add(sortByDueDate);
        panel.add(sortByCompleted);

      
        sortByName.addActionListener(e -> sortTable());
        sortByDueDate.addActionListener(e -> sortTable());
        sortByCompleted.addActionListener(e -> sortTable());

        return panel;
    }


    private void addTodo() {
        try {
            Date selected = (Date) datePicker.getModel().getValue();
            if (selected == null) {
                throw new IllegalArgumentException("Please select a due date.");
            }

            LocalDate dueDate = selected.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            service.add(nameField.getText(), dueDate);
            refresh();
            nameField.setText("");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void sortTable() {
        List<TodoItem> todos = service.getAll();

        if (sortByName.isSelected()) {
            todos.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if (sortByDueDate.isSelected()) {
            todos.sort((a, b) -> a.getDueDate().compareTo(b.getDueDate()));
        } else if (sortByCompleted.isSelected()) {
            todos.sort((a, b) -> Boolean.compare(a.isCompleted(), b.isCompleted()));
        }

        tableModel.setData(todos);
    }

    
    private void toggleSelected() {
        int row = table.getSelectedRow();
        if (row != -1) {
            service.toggle((String) tableModel.getValueAt(row, 0));
            refresh();
        }
    }

   
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row != -1) {
            service.delete((String) tableModel.getValueAt(row, 0));
            refresh();
        }
    }

   
    private void refresh() {
        tableModel.setData(service.getAll());
        sortTable();
    }

  
    private void toggleColumn(JTable table, TableColumn column, boolean show) {
        if (show) {
            if (!isColumnVisible(table, column)) {
                table.addColumn(column);
                table.moveColumn(table.getColumnCount() - 1, getOriginalColumnIndex(column));
            }
        } else {
            if (isColumnVisible(table, column)) {
                table.removeColumn(column);
            }
        }
    }

    private boolean isColumnVisible(JTable table, TableColumn column) {
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            if (table.getColumnModel().getColumn(i) == column) {
                return true;
            }
        }
        return false;
    }

    private int getOriginalColumnIndex(TableColumn column) {
        if (column == dueDateColumn) return 1;
        if (column == completedColumn) return 2;
        return 0;
    }
}

