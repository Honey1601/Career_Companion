package service;

import java.util.List;
import java.util.Map;

public interface TaskService {
    void addTask(String taskText);
    void updateTask(int taskId, String newText, String status);
    void completeNextTask();
    void deleteTask(int taskId);
    List<Map<String, String>> getTasks(String filter);
}
