package service;

import databaseConnection.DBConnection;

import java.sql.*;
import java.util.*;

public class ResumeServiceImpl implements ResumeService {

    private static final List<String> ACTION_VERBS = Arrays.asList(
            "led","managed","developed","designed","implemented","created",
            "improved","optimized","achieved","coordinated","analyzed",
            "launched","mentored","streamlined","delivered","built"
    );

    private static final List<String> FILLER_WORDS = Arrays.asList(
            "just","really","very","maybe","stuff","things","basically","actually","kind of"
    );

    @Override
    public void saveResume(String content) {
        String sql = "INSERT INTO resumes(content) VALUES(?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, content);
            ps.executeUpdate();
            System.out.println("✅ Resume saved to DB.");
        } catch (SQLException e) {
            System.out.println("Failed to save resume: " + e.getMessage());
        }
    }

    @Override
    public List<String> listResumes() {
        List<String> resumes = new ArrayList<>();
        String sql = "SELECT id, LEFT(content,200) AS preview, created_at FROM resumes ORDER BY id DESC LIMIT 10";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String preview = "#" + rs.getInt("id") + " — " + rs.getString("created_at") + "\n"
                               + "Preview: " + rs.getString("preview") + "\n----";
                resumes.add(preview);
            }
        } catch (SQLException e) {
            System.out.println("DB error listing resumes: " + e.getMessage());
        }
        return resumes;
    }

    @Override
    public String getResumeById(int id) {
        String sql = "SELECT content, created_at FROM resumes WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Created: " + rs.getString("created_at") + "\nContent:\n" + rs.getString("content");
                } else {
                    return "Resume not found.";
                }
            }
        } catch (SQLException e) {
            return "DB error: " + e.getMessage();
        }
    }

    @Override
    public String analyzeResume(String content) {
        String lower = content.toLowerCase();
        String[] tokens = lower.split("\\s+");
        int wordCount = tokens.length;

        int actionCount = 0;
        for (String v : ACTION_VERBS) {
            if (lower.contains(v)) actionCount++;
        }

        int fillerCount = 0;
        for (String f : FILLER_WORDS) {
            if (lower.contains(f)) fillerCount++;
        }

        Map<String,Integer> freq = new HashMap<>();
        for (String t : tokens) {
            String w = cleanWord(t);
            if (w.length() < 3) continue;
            freq.put(w, freq.getOrDefault(w, 0) + 1);
        }
        List<String> repeated = new ArrayList<>();
        for (Map.Entry<String,Integer> e : freq.entrySet()) {
            if (e.getValue() > 3) repeated.add(e.getKey());
        }

        int score = 50;
        score += Math.min(actionCount * 4, 28);
        score -= Math.min(fillerCount * 2, 16);
        score -= Math.min(repeated.size() * 2, 14);
        if (score < 0) score = 0;
        if (score > 100) score = 100;

        StringBuilder sb = new StringBuilder();
        sb.append("Word count: ").append(wordCount).append("\n");
        sb.append("Action verbs found: ").append(actionCount).append("\n");
        sb.append("Filler words found: ").append(fillerCount).append("\n");
        sb.append("Repeated words (>3 times): ").append(repeated).append("\n");
        sb.append("ATS Score (0-100): ").append(score).append("\n");

        return sb.toString();
    }

    private String cleanWord(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }
}
