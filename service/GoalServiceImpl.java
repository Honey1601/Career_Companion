package service;
import databaseConnection.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoalServiceImpl implements GoalService {
    @Override
    public void addGoal(String goal) {
        String sql = "INSERT INTO goals (name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, goal);
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int goalId = rs.getInt(1);
                    System.out.println("✅ Goal added with ID: " + goalId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding goal: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteGoal(int goalId) {
        // The ON DELETE CASCADE in the foreign key will handle related records
        String sql = "DELETE FROM goals WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, goalId);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Goal deleted successfully");
            } else {
                System.out.println("No goal found with ID: " + goalId);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting goal: " + e.getMessage());
        }
    }
    
    @Override
    public List<String> getGoals() {
        List<String> goals = new ArrayList<>();
        String sql = "SELECT id, name, status, completed_at FROM goals ORDER BY status, completed_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String status = rs.getString("status");
                Timestamp completedAt = rs.getTimestamp("completed_at");
                
                String goalInfo = String.format("ID: %d | %s | Status: %s", 
                    id, name, status);
                
                if (completedAt != null) {
                    goalInfo += String.format(" | Completed: %s", completedAt);
                }
                
                goals.add(goalInfo);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching goals: " + e.getMessage());
        }
        
        return goals;
    }
    
    @Override
    public void addTaskToGoal(int goalId, int taskId) {
        String sql = "INSERT INTO goal_tasks (goal_id, task_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, goalId);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();
            System.out.println("✅ Task added to goal successfully");
        } catch (SQLException e) {
            System.err.println("Error adding task to goal: " + e.getMessage());
        }
    }
    
    @Override
    public void markGoalAsCompleted(int goalId) {
        // The trigger will handle logging and setting the completed_at timestamp.
        String sql = "UPDATE goals SET status = 'COMPLETED' WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, goalId);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Goal marked as completed");
            } else {
                System.out.println("No goal found with ID: " + goalId);
            }
        } catch (SQLException e) {
            System.err.println("Error marking goal as completed: " + e.getMessage());
        }
    }
    
    @Override
    public List<String> getGoalAchievementLogs(int goalId) {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT achieved_at, message FROM goal_achievement_logs WHERE goal_id = ? ORDER BY achieved_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, goalId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp achievedAt = rs.getTimestamp("achieved_at");
                    String message = rs.getString("message");
                    logs.add(String.format("[%s] %s", achievedAt, message));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching achievement logs: " + e.getMessage());
        }
        
        return logs;
    }
}
