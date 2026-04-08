package com.example.todolist.datamodel;

import com.example.todolist.data.model.TodoItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TodoData {
    private static final TodoData instance = new TodoData();
    private static final String FILENAME = "TodoListItems.txt";
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private ObservableList<TodoItem> todoItems;

    private TodoData() {
        todoItems = FXCollections.observableArrayList();
        // Optionnel : exemples
        todoItems.add(new TodoItem("Faire les courses", "Acheter lait, pain", LocalDate.now().plusDays(1)));
        todoItems.add(new TodoItem("RDV", "Dentiste", LocalDate.now().plusDays(3)));
    }

    public static TodoData getInstance() {
        return instance;
    }

    public ObservableList<TodoItem> getTodoItems() {
        return todoItems;
    }

    public void addTodoItem(TodoItem item) {
        if (item == null) return;
        todoItems.add(item);
    }

    public void removeTodoItem(TodoItem item) {
        if (item == null) return;
        todoItems.remove(item);
    }

    public void loadTodoItems() throws IOException {
        ObservableList<TodoItem> loaded = FXCollections.observableArrayList();
        Path path = Paths.get(FILENAME);

        if (!Files.exists(path)) {
            this.todoItems = loaded;
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length >= 3) {
                    String shortDesc = parts[0];
                    String details = parts[1];
                    String dateStr = parts[2];
                    LocalDate date = null;
                    if (dateStr != null && !dateStr.isBlank()) {
                        date = LocalDate.parse(dateStr, formatter);
                    }
                    loaded.add(new TodoItem(shortDesc, details, date));
                }
            }
        }
        this.todoItems = loaded;
    }

    public void storeTodoItems() throws IOException {
        if (todoItems == null) {
            todoItems = FXCollections.observableArrayList();
        }

        Path path = Paths.get(FILENAME);
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (TodoItem item : todoItems) {
                String dateStr = item.getDeadline() != null ? item.getDeadline().format(formatter) : "";
                bw.write(String.format("%s\t%s\t%s",
                        safe(item.getShortDescription()),
                        safe(item.getDetails()),
                        dateStr));
                bw.newLine();
            }
        }
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replace("\t", " ").replace("\r", " ").replace("\n", " ");
    }
}
