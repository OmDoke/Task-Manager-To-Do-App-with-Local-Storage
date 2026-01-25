package com.doapp.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_FOLDER = "Do";
    private static final String DB_NAME = "do_app.db";
    private static final String CONNECTION_STRING_PREFIX = "jdbc:sqlite:";

    private static DatabaseManager instance;
    private String dbPath;

    private DatabaseManager() {
        initializeDbPath();
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initializeDbPath() {
        String appData = System.getenv("LOCALAPPDATA");
        File doFolder;

        if (appData != null && !appData.isEmpty()) {
            doFolder = new File(appData, DB_FOLDER);
        } else {
            // Fallback to Documents if AppData is not found
            String userHome = System.getProperty("user.home");
            doFolder = new File(userHome + "\\Documents", DB_FOLDER);
        }

        if (!doFolder.exists()) {
            boolean created = doFolder.mkdirs();
            if (!created && !doFolder.exists()) {
                System.err.println("Failed to create database directory: " + doFolder.getAbsolutePath());
            }
        }

        this.dbPath = new File(doFolder, DB_NAME).getAbsolutePath();
        System.out.println("Database path: " + this.dbPath);
    }

    private void initializeDatabase() {
        String createTasksTable = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    status TEXT NOT NULL,
                    priority TEXT NOT NULL,
                    due_date TEXT,
                    due_time TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTasksTable);
            
            // Try to add due_time column if it doesn't exist (for existing DBs)
            try {
                stmt.execute("ALTER TABLE tasks ADD COLUMN due_time TEXT;");
            } catch (SQLException ignored) {
                // Column likely already exists
            }
            
        } catch (SQLException e) {

            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONNECTION_STRING_PREFIX + dbPath);
    }
    
    public String getDbPath() {
        return dbPath;
    }
}
