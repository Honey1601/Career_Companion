package service;

import java.util.List;

public interface GoalService {
    void addGoal(String goal);
    void deleteGoal(int goalId);
    List<String> getGoals();
    void addTaskToGoal(int goalId, int taskId);
    void markGoalAsCompleted(int goalId);
    List<String> getGoalAchievementLogs(int goalId);
}
