package com.doapp.controller;

import com.doapp.dao.TaskDAO;
import com.doapp.model.Task;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;

public class MainController {

    @FXML private TextField searchField;
    @FXML private ListView<Task> taskListView;
    @FXML private VBox detailsPane;
    
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<Task.Priority> priorityComboBox;
    @FXML private ComboBox<Task.Status> statusComboBox;
    @FXML private DatePicker dueDatePicker;
    @FXML private ComboBox<LocalTime> dueTimeComboBox;
    
    @FXML private Button saveButton;
    @FXML private Button deleteButton;

    private final com.doapp.service.NotificationService notificationService = new com.doapp.service.NotificationService();
    private final TaskDAO taskDAO = new TaskDAO();
    private ObservableList<Task> masterData = FXCollections.observableArrayList();
    private FilteredList<Task> filteredData;
    private final ObjectProperty<Task> currentTask = new SimpleObjectProperty<>();

    @FXML
    public void initialize() {
        // Initialize Combo boxes
        priorityComboBox.getItems().setAll(Task.Priority.values());
        statusComboBox.getItems().setAll(Task.Status.values());

        // Populate Time ComboBox
        java.util.List<LocalTime> times = new java.util.ArrayList<>();
        for (int h = 0; h < 24; h++) {
             times.add(LocalTime.of(h, 0));
             times.add(LocalTime.of(h, 30));
        }
        dueTimeComboBox.getItems().setAll(times);

        // Load data
        loadData();

        // Bind List
        filteredData = new FilteredList<>(masterData, p -> true);
        taskListView.setItems(filteredData);
        taskListView.setCellFactory(param -> new TaskListCell());
        
        // Selection listener
        taskListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> selectTask(newVal)
        );

        // Search listener
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(task -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return task.getTitle().toLowerCase().contains(lowerCaseFilter);
            });
        });

        // Initially disable details pane if no selection (or creating new)
        detailsPane.setDisable(true);
        
        startNotificationScheduler();
    }
    
    private void startNotificationScheduler() {
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.seconds(30), event -> checkUpcomingTasks())
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }
    
    private void checkUpcomingTasks() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime twoMinutesLater = now.plusMinutes(2);
        
        for (Task task : masterData) {
            if (task.getStatus() == Task.Status.DONE) continue;
            
            if (task.getDueDate() != null && task.getDueTime() != null) {
                java.time.LocalDateTime dueDateTime = java.time.LocalDateTime.of(task.getDueDate(), task.getDueTime());
                
                // If due in the next 2 minutes (and hasn't passed more than 30s ago to avoid spam on restart if overdue)
                if (dueDateTime.isAfter(now) && dueDateTime.isBefore(twoMinutesLater)) {
                    notificationService.showNotification("Task Due Soon", task.getTitle() + " is due at " + task.getDueTime());
                }
            }
        }
    }
    
    private void loadData() {
        masterData.setAll(taskDAO.findAll());
    }

    private void selectTask(Task task) {
        currentTask.set(task);
        if (task != null) {
            detailsPane.setDisable(false);
            titleField.setText(task.getTitle());
            descriptionArea.setText(task.getDescription());
            priorityComboBox.setValue(task.getPriority());
            statusComboBox.setValue(task.getStatus());
            dueDatePicker.setValue(task.getDueDate());
            dueTimeComboBox.setValue(task.getDueTime());
        } else {
            detailsPane.setDisable(true);
            clearForm();
        }
    }
    
    private void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        priorityComboBox.setValue(null);
        statusComboBox.setValue(null);
        dueDatePicker.setValue(null);
        dueTimeComboBox.setValue(null);
    }

    @FXML
    private void handleAddTask() {
        Task newTask = new Task();
        newTask.setTitle("New Task");
        try {
            taskDAO.insert(newTask);
            masterData.add(newTask);
            taskListView.getSelectionModel().select(newTask);
            titleField.requestFocus();
        } catch (Exception e) {
            showAlert("Error", "Could not create task: " + e.getMessage());
        }
    }

    @FXML
    private void handleSaveTask() {
        Task task = currentTask.get();
        if (task != null) {
            task.setTitle(titleField.getText());
            task.setDescription(descriptionArea.getText());
            task.setPriority(priorityComboBox.getValue());
            task.setStatus(statusComboBox.getValue());
            task.setDueDate(dueDatePicker.getValue());
            
            task.setDueTime(dueTimeComboBox.getValue());
            
            try {
                taskDAO.update(task);
                taskListView.refresh(); // Refresh list to show changes
                showInfo("Success", "Task saved successfully.");
                handleAddTask(); // Redirect to Add New
            } catch (Exception e) {
                showAlert("Error", "Could not save task: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteTask() {
        Task task = currentTask.get();
        if (task != null) {
            try {
                taskDAO.delete(task);
                masterData.remove(task);
                clearForm();
                showInfo("Success", "Task deleted successfully.");
            } catch (Exception e) {
                showAlert("Error", "Could not delete task: " + e.getMessage());
            }
        }
    }

    @FXML private void handleFilterAll() { filteredData.setPredicate(t -> true); }
    
    @FXML private void handleFilterToday() {
        filteredData.setPredicate(t -> t.getDueDate() != null && t.getDueDate().equals(LocalDate.now()));
    }
    
    @FXML private void handleFilterOverdue() {
        filteredData.setPredicate(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getStatus() != Task.Status.DONE);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
