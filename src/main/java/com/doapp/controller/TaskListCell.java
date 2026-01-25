package com.doapp.controller;

import com.doapp.model.Task;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TaskListCell extends ListCell<Task> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd");

    @Override
    protected void updateItem(Task task, boolean empty) {
        super.updateItem(task, empty);

        if (empty || task == null) {
            setText(null);
            setGraphic(null);
            setStyle("");
        } else {
            // Simple text representation for now, or could use a layout
            String dateStr = task.getDueDate() != null ? task.getDueDate().format(DATE_FMT) : "No Date";
            String text = String.format("%s\n%s • %s • %s", 
                task.getTitle(), 
                task.getStatus(), 
                task.getPriority(),
                dateStr
            );
            
            setText(text);
            
            // Highlight overdue
            if (task.getStatus() != Task.Status.DONE 
                && task.getDueDate() != null 
                && task.getDueDate().isBefore(LocalDate.now())) {
                setStyle("-fx-text-fill: red;");
            } else if (task.getStatus() == Task.Status.DONE) {
                setStyle("-fx-text-fill: grey; -fx-strikethrough: true;");
            } else {
                setStyle("-fx-text-fill: black;");
            }
        }
    }
}
