package service;

import databaseConnection.DBConnection;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class JDMatchingServiceImpl implements JDMatchingService {
    @Override
    public Set<String> findMissingKeywords(String resumeText, String jobDescription) {
        Set<String> resumeSet = tokenizeWords(resumeText.toLowerCase(), 3);
        Set<String> jdSet = tokenizeWords(jobDescription.toLowerCase(), 3);

        jdSet.removeAll(resumeSet);
        
        // Log this matching operation
        logMatchingOperation(jdSet.size());
        
        return jdSet;
    }

    private Set<String> tokenizeWords(String text, int minLength) {
        Set<String> out = new HashSet<>();
        String[] tokens = text.split("\\s+");
        for (String t : tokens) {
            String w = cleanWord(t.toLowerCase());
            if (w.length() >= minLength) out.add(w);
        }
        return out;
    }

    private String cleanWord(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }
    
    private void logMatchingOperation(int missingKeywordsCount) {
        String sql = "INSERT INTO logs (message) VALUES (?)";
        String message = String.format("Performed JD matching. Found %d missing keywords.", missingKeywordsCount);
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to log JD matching operation: " + e.getMessage());
        }
    }
}
