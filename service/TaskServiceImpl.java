package service;

import databaseConnection.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskServiceImpl implements TaskService {
    @Override
    public void addTask(String taskText) {
        String sql = "INSERT INTO tasks(name) VALUES(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taskText);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("DB error adding task: " + e.getMessage());
        }
    }

    @Override
    public void updateTask(int taskId, String newText, String status) {
        StringBuilder sql = new StringBuilder("UPDATE tasks SET ");
        if (newText != null && !newText.isEmpty()) {
            sql.append("name = ? ");
        } else if (status != null && !status.isEmpty()) {
            sql.append("status = ? ");
        } else {
            System.out.println("No update information provided.");
            return;
        }
        sql.append("WHERE id = ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (newText != null && !newText.isEmpty()) {
                ps.setString(1, newText);
            } else {
                ps.setString(1, status);
            }
            ps.setInt(2, taskId);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Task updated.");
            } else {
                System.out.println("Task not found.");
            }
        } catch (SQLException e) {
            System.out.println("DB error updating task: " + e.getMessage());
        }
    }

    @Override
    public void completeNextTask() {
        String sql = "UPDATE tasks SET status='DONE' WHERE id = (SELECT id FROM (SELECT id FROM tasks WHERE status='PENDING' ORDER BY id ASC LIMIT 1) as t)";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            int rowsAffected = stmt.executeUpdate(sql);
            if (rowsAffected > 0) {
                System.out.println("Completed the next pending task.");
            } else {
                System.out.println("No pending tasks to complete.");
            }
        } catch (SQLException e) {
            System.out.println("Failed to complete next task: " + e.getMessage());
        }
    }

    @Override
    public void deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Deleted task id " + taskId);
            } else {
                System.out.println("No task found.");
            }
        } catch (SQLException e) {
            System.out.println("DB error deleting task: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, String>> getTasks(String filter) {
        List<Map<String, String>> tasks = new ArrayList<>();
        String sql = "SELECT id, name, status, created_at, completed_at FROM tasks";
        switch (filter.toLowerCase()) {
            case "pending":
                sql += " WHERE status='PENDING' ORDER BY id ASC";
                break;
            case "done":
                sql += " WHERE status='DONE' ORDER BY completed_at DESC";
                break;
            default:
                sql += " ORDER BY id ASC";
                break;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, String> task = new HashMap<>();
                task.put("id", rs.getString("id"));
                task.put("name", rs.getString("name"));
                task.put("status", rs.getString("status"));
                task.put("created_at", rs.getString("created_at"));
                task.put("completed_at", rs.getString("completed_at"));
                tasks.add(task);
            }
        } catch (SQLException e) {
            System.out.println("DB error getting tasks: " + e.getMessage());
        }
        return tasks;
    }
}
