package service;

import java.util.List;

public interface ResumeService {
    void saveResume(String content);
    String analyzeResume(String content);
    List<String> listResumes();
    String getResumeById(int id);
}
