package model;

public class Goal {
    private String goalName;
    private int targetTasks;
    private String deadline = "";   // yyyy-MM-dd
    private int completedTasks = 0; // 현재까지 완료한 작업 수

    public Goal() {}

    public Goal(String goalName, int targetTasks) {
        this.goalName = goalName;
        this.targetTasks = targetTasks;
    }

    public Goal(String goalName, int targetTasks, String deadline) {
        this.goalName = goalName;
        this.targetTasks = targetTasks;
        this.deadline = deadline;
    }

    public String getGoalName() { return goalName; }
    public void setGoalName(String goalName) { this.goalName = goalName; }

    public int getTargetTasks() { return targetTasks; }
    public void setTargetTasks(int targetTasks) { this.targetTasks = targetTasks; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public int getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }
}