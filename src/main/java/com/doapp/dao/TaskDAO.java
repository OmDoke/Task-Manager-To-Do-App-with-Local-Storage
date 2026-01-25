package com.doapp.dao;

import com.doapp.db.DatabaseManager;
import com.doapp.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    private final DatabaseManager dbManager;

    public TaskDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public void insert(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (title, description, status, priority, due_date, due_time, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getStatus().name());
            pstmt.setString(4, task.getPriority().name());
            pstmt.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            pstmt.setString(6, task.getDueTime() != null ? task.getDueTime().toString() : null);
            pstmt.setString(7, task.getCreatedAt().toString());
            pstmt.setString(8, task.getUpdatedAt().toString());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating task failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating task failed, no ID obtained.");
                }
            }
        }
    }

    public void update(Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, description = ?, status = ?, priority = ?, due_date = ?, due_time = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getStatus().name());
            pstmt.setString(4, task.getPriority().name());
            pstmt.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            pstmt.setString(6, task.getDueTime() != null ? task.getDueTime().toString() : null);
            pstmt.setString(7, LocalDateTime.now().toString()); // Update updated_at
            pstmt.setInt(8, task.getId());

            pstmt.executeUpdate();
        }
    }

    public void delete(Task task) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, task.getId());
            pstmt.executeUpdate();
        }
    }

    public ObservableList<Task> findAll() {
        ObservableList<Task> tasks = FXCollections.observableArrayList();
        String sql = "SELECT * FROM tasks ORDER BY due_date ASC, due_time ASC, priority DESC"; // Updated sort

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setStatus(Task.Status.valueOf(rs.getString("status")));
                task.setPriority(Task.Priority.valueOf(rs.getString("priority")));
                
                String dueDateStr = rs.getString("due_date");
                if (dueDateStr != null) {
                    task.setDueDate(LocalDate.parse(dueDateStr));
                }
                
                String dueTimeStr = rs.getString("due_time");
                if (dueTimeStr != null) {
                    task.setDueTime(LocalTime.parse(dueTimeStr));
                }

                task.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
                task.setUpdatedAt(LocalDateTime.parse(rs.getString("updated_at")));

                tasks.add(task);
            }
        } catch (SQLException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }
}
