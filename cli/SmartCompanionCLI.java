package cli;

import model.Roadmap;
import service.*;
import databaseConnection.DBConnection;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SmartCompanionCLI {
    private final Scanner sc = new Scanner(System.in);
    private final ResumeService resumeService;
    private final TaskService taskService;
    private final GoalService goalService;
    private final JDMatchingService jdMatchingService;
    private final Map<String, Roadmap> roadmaps;

    public SmartCompanionCLI() {
        // Initialize services
        this.resumeService = new ResumeServiceImpl();
        this.taskService = new TaskServiceImpl();
        this.goalService = new GoalServiceImpl();
        this.jdMatchingService = new JDMatchingServiceImpl();
        this.roadmaps = Roadmap.getAllRoadmaps();
    }

    public void start() {
        System.out.println("=== Smart Companion CLI (MySQL) ===");
        printQuickStartNote();
        
        while (true) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            
            switch (choice) {
                case "1": resumeMenu(); break;
                case "2": jdMatchingMenu(); break;
                case "3": roadmapMenu(); break;
                case "4": taskManagerMenu(); break;
                case "5": goalsManagerMenu(); break;
                case "6": logsMenu(); break;
                case "7": exportAllToFile(); break;
                case "0": 
                    System.out.println("Exiting... Goodbye!"); 
                    sc.close();
                    return;
                default: 
                    System.out.println("Invalid choice — try again."); 
                    break;
            }
        }
    }
    
    private void printQuickStartNote() {
        System.out.println("Note: Ensure MySQL is running and DB 'smart_companion' exists with tables+triggers.");
        System.out.println("Edit USER/PASS constants in DBConnection if needed.\n");
    }
    
    private void printMainMenu() {
        System.out.println("\napp.Main Menu:");
        System.out.println("[1] Resume — Save / List / View / Analyze");
        System.out.println("[2] JD Matching (Resume vs Job Description)");
        System.out.println("[3] Career Roadmaps (view & add to goals)");
        System.out.println("[4] Task Manager (Add / Update / Delete / View)");
        System.out.println("[5] Goals Manager (Add / Delete / View)");
        System.out.println("[6] Logs (view / clear)");
        System.out.println("[7] Export Tasks/Goals/Logs to text file");
        System.out.println("[0] Exit");
        System.out.print("> ");
    }
    
    private void resumeMenu() {
        while (true) {
            System.out.println("\nResume Menu:");
            System.out.println("[1] Paste & Save Resume (and analyze)");
            System.out.println("[2] List recent saved resumes (preview)");
            System.out.println("[3] View resume by ID");
            System.out.println("[4] Analyze a pasted resume (no save)");
            System.out.println("[0] Back");
            System.out.print("> ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": saveAndAnalyzeResume(); break;
                case "2": listResumes(); break;
                case "3": viewResumeById(); break;
                case "4": analyzePastedResume(); break;
                case "0": return;
                default: System.out.println("Invalid."); break;
            }
        }
    }

    private void saveAndAnalyzeResume() {
        System.out.println("Paste resume lines. Type a single line 'END' to finish:");
        String content = readMultilineInput();
        if (content.trim().isEmpty()) { System.out.println("No content."); return; }

        resumeService.saveResume(content);

        new Thread(() -> {
            String report = resumeService.analyzeResume(content);
            System.out.println("\n--- Resume Analysis ---\n" + report);
        }).start();
    }

    private void listResumes() {
        List<String> resumes = resumeService.listResumes();
        System.out.println("\nRecent Resumes (id — created_at):\n");
        if (resumes.isEmpty()) {
            System.out.println("No resumes found.");
            return;
        }
        resumes.forEach(System.out::println);
    }

    private void viewResumeById() {
        System.out.print("Enter resume ID: ");
        String idStr = sc.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (Exception e) {
            System.out.println("Invalid id.");
            return;
        }
        String resume = resumeService.getResumeById(id);
        System.out.println(resume);
    }

    private void analyzePastedResume() {
        System.out.println("Paste resume lines. Type 'END' on new line to finish:");
        String content = readMultilineInput();
        if (content.trim().isEmpty()) { System.out.println("No content."); return; }

        new Thread(() -> {
            String report = resumeService.analyzeResume(content);
            System.out.println("\n--- Resume Analysis (no save) ---\n" + report);
        }).start();
    }

    private void jdMatchingMenu() {
        System.out.println("\nJD Matching — compare resume to JD and show missing keywords.");
        System.out.println("Paste resume (END to finish):");
        String resume = readMultilineInput();
        if (resume.trim().isEmpty()) { System.out.println("No resume."); return; }
        System.out.println("Paste Job Description (END):");
        String jd = readMultilineInput();
        if (jd.trim().isEmpty()) { System.out.println("No JD."); return; }

        Set<String> missingKeywords = jdMatchingService.findMissingKeywords(resume, jd);

        System.out.println("\nMissing keywords (from JD not present in resume):");
        if (missingKeywords.isEmpty()) {
            System.out.println("None — good match!");
        } else {
            System.out.println(String.join(", ", missingKeywords));
        }
    }
    
    private void roadmapMenu() {
        while (true) {
            System.out.println("\nCareer Roadmap Menu:");
            System.out.println("[1] List available roles");
            System.out.println("[2] Show roadmap for a role");
            System.out.println("[3] Add that roadmap's steps to Goals in DB");
            System.out.println("[0] Back");
            System.out.print("> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    System.out.println("Available roles:");
                    for (String r : roadmaps.keySet()) System.out.println(" - " + r);
                    break;
                case "2":
                    System.out.print("Enter role name exactly: ");
                    String role = sc.nextLine().trim();
                    showRoadmap(role);
                    break;
                case "3":
                    System.out.print("Enter role name to add steps to Goals: ");
                    String r2 = sc.nextLine().trim();
                    addRoadmapStepsToGoals(r2);
                    break;
                case "0": return;
                default: System.out.println("Invalid."); break;
            }
        }
    }

    private void showRoadmap(String role) {
        Roadmap roadmap = roadmaps.get(role);
        if (roadmap == null) {
            System.out.println("Role not found.");
            return;
        }
        System.out.println("\nRoadmap for " + role + ":");
        int i = 1;
        for (String s : roadmap.getSteps()) {
            System.out.println(i++ + ". " + s);
        }
    }

    private void addRoadmapStepsToGoals(String role) {
        Roadmap roadmap = roadmaps.get(role);
        if (roadmap == null) {
            System.out.println("Role not found.");
            return;
        }
        for (String step : roadmap.getSteps()) {
            goalService.addGoal(step);
        }
        System.out.println("Added roadmap steps to Goals.");
    }

    private void taskManagerMenu() {
        while (true) {
            System.out.println("\nTask Manager:");
            System.out.println("[1] Add Task");
            System.out.println("[2] Update Task (name/status)");
            System.out.println("[3] Complete next PENDING task (FIFO)");
            System.out.println("[4] Delete Task (by id)");
            System.out.println("[5] View tasks (all / pending / done)");
            System.out.println("[0] Back");
            System.out.print("> ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": addTask(); break;
                case "2": updateTask(); break;
                case "3": completeNextTask(); break;
                case "4": deleteTask(); break;
                case "5": viewTasksMenu(); break;
                case "0": return;
                default: System.out.println("Invalid."); break;
            }
        }
    }

    private void addTask() {
        System.out.print("Enter task text: ");
        String text = sc.nextLine().trim();
        if (text.isEmpty()) {
            System.out.println("Empty task.");
            return;
        }
        taskService.addTask(text);
        System.out.println("✅ Task added.");
    }

    private void updateTask() {
        System.out.print("Enter task ID to update: ");
        String idS = sc.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idS);
        } catch (Exception e) {
            System.out.println("Invalid id.");
            return;
        }

        System.out.println("What to update?");
        System.out.println("[1] Change name/text");
        System.out.println("[2] Change status (PENDING/DONE)");
        System.out.print("> ");
        String opt = sc.nextLine().trim();
        if ("1".equals(opt)) {
            System.out.print("Enter new task text: ");
            String newText = sc.nextLine().trim();
            if (newText.isEmpty()) {
                System.out.println("Empty text.");
                return;
            }
            taskService.updateTask(id, newText, null);
        } else if ("2".equals(opt)) {
            System.out.print("Enter new status (PENDING/DONE): ");
            String status = sc.nextLine().trim().toUpperCase();
            if (!status.equals("PENDING") && !status.equals("DONE")) {
                System.out.println("Invalid status.");
                return;
            }
            taskService.updateTask(id, null, status);
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void completeNextTask() {
        taskService.completeNextTask();
    }

    private void deleteTask() {
        System.out.print("Enter ID: ");
        String idS = sc.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idS);
        } catch (Exception e) {
            System.out.println("Invalid id.");
            return;
        }
        taskService.deleteTask(id);
    }

    private void viewTasksMenu() {
        System.out.println("View: [1] All  [2] Pending  [3] Done");
        System.out.print("> ");
        String opt = sc.nextLine().trim();
        String filter;
        switch (opt) {
            case "1": filter = "all"; break;
            case "2": filter = "pending"; break;
            case "3": filter = "done"; break;
            default: System.out.println("Invalid."); return;
        }
        List<Map<String, String>> tasks = taskService.getTasks(filter);
        System.out.println("\nTasks:");
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        for (Map<String, String> task : tasks) {
            System.out.println(task.get("id") + ": " + task.get("name") +
                    " [" + task.get("status") + "] (" + task.get("created_at") + ")");
        }
    }
    
    private void goalsManagerMenu() {
        while (true) {
            System.out.println("\nGoals Manager:");
            System.out.println("[1] Add Goal");
            System.out.println("[2] Delete Goal by ID");
            System.out.println("[3] View Goals");
            System.out.println("[4] Add Task to Goal");
            System.out.println("[5] Mark Goal as Completed");
            System.out.println("[6] View Goal Achievement Logs");
            System.out.println("[0] Back");
            System.out.print("> ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": addGoal(); break;
                case "2": deleteGoalById(); break;
                case "3": viewGoals(); break;
                case "4": addTaskToGoal(); break;
                case "5": markGoalAsCompleted(); break;
                case "6": viewGoalLogs(); break;
                case "0": return;
                default: System.out.println("Invalid."); break;
            }
        }
    }

    private void addGoal() {
        System.out.print("Enter goal text: ");
        String g = sc.nextLine().trim();
        if (g.isEmpty()) {
            System.out.println("Empty.");
            return;
        }
        goalService.addGoal(g);
    }

    private void deleteGoalById() {
        System.out.print("Goal ID to delete: ");
        String idS = sc.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(idS);
        } catch (Exception e) {
            System.out.println("Invalid id.");
            return;
        }
        goalService.deleteGoal(id);
    }

    private void viewGoals() {
        List<String> goals = goalService.getGoals();
        System.out.println("\nGoals:");
        if (goals.isEmpty()) {
            System.out.println("No goals found.");
            return;
        }
        goals.forEach(System.out::println);
    }

    private void addTaskToGoal() {
        System.out.print("Enter Goal ID: ");
        int goalId;
        try {
            goalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Goal ID.");
            return;
        }

        System.out.print("Enter Task ID to associate: ");
        int taskId;
        try {
            taskId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Task ID.");
            return;
        }
        goalService.addTaskToGoal(goalId, taskId);
    }

    private void markGoalAsCompleted() {
        System.out.print("Enter Goal ID to mark as completed: ");
        int goalId;
        try {
            goalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Goal ID.");
            return;
        }
        goalService.markGoalAsCompleted(goalId);
    }

    private void viewGoalLogs() {
        System.out.print("Enter Goal ID to view logs: ");
        int goalId;
        try {
            goalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Goal ID.");
            return;
        }
        List<String> logs = goalService.getGoalAchievementLogs(goalId);
        System.out.println("\nAchievement Logs for Goal " + goalId + ":");
        if (logs.isEmpty()) {
            System.out.println("No logs found.");
            return;
        }
        logs.forEach(System.out::println);
    }

    private void logsMenu() {
        while (true) {
            System.out.println("\nLogs Menu:");
            System.out.println("[1] View latest logs");
            System.out.println("[2] Clear logs (DELETE ALL) -- irreversible");
            System.out.println("[0] Back");
            System.out.print("> ");
            String ch = sc.nextLine().trim();
            if ("1".equals(ch)) viewLogs();
            else if ("2".equals(ch)) clearLogs();
            else if ("0".equals(ch)) return;
            else System.out.println("Invalid.");
        }
    }

    private void viewLogs() {
        String sql = "SELECT message, created_at FROM logs ORDER BY id DESC LIMIT 200";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nRecent Logs:");
            while (rs.next()) {
                System.out.println("[" + rs.getString("created_at") + "] " + rs.getString("message"));
            }
        } catch (SQLException e) {
            System.out.println("DB error reading logs: " + e.getMessage());
        }
    }

    private void clearLogs() {
        System.out.print("Are you sure you want to clear ALL logs? This cannot be undone. (yes/no): ");
        String confirm = sc.nextLine().trim();
        if (!"yes".equalsIgnoreCase(confirm)) {
            System.out.println("Cancelled.");
            return;
        }

        String sql = "DELETE FROM logs";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int rows = ps.executeUpdate();
            System.out.println(rows + " log entries deleted.");
        } catch (SQLException e) {
            System.err.println("Error clearing logs: " + e.getMessage());
        }
    }

    private void exportAllToFile() {
        String filename = "smart_companion_export_" + System.currentTimeMillis() + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=== Smart Companion Data Export ===");

            // Export Tasks
            writer.println("\n--- Tasks ---");
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM tasks ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    writer.println(rs.getInt("id") + ". " + rs.getString("name") + " [" + rs.getString("status") + "] (" + rs.getString("created_at") + ")");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            // Export Goals
            writer.println("\n--- Goals ---");
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM goals ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) writer.println(rs.getInt("id") + ". " + rs.getString("name") + " (" + rs.getString("created_at") + ")");
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            // Export Logs
            writer.println("\n--- Logs ---");
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM logs ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) writer.println("[" + rs.getString("created_at") + "] " + rs.getString("message"));
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            System.out.println("Exported data to file: " + filename);
        } catch (IOException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    // Utility methods
    private String readMultilineInput() {
        StringBuilder content = new StringBuilder();
        String line;
        while (!(line = sc.nextLine()).equals("END")) {
            content.append(line).append("\n");
        }
        return content.toString().trim();
    }
}
