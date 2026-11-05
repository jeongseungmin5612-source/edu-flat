package model;

public class Goal {
    private String goalName;
    private int targetTasks;

    public Goal() {}

    public Goal(String goalName, int targetTasks) {
        this.goalName = goalName;
        this.targetTasks = targetTasks;
    }

    public String getGoalName() { return goalName; }
    public void setGoalName(String goalName) { this.goalName = goalName; }

    public int getTargetTasks() { return targetTasks; }
    public void setTargetTasks(int targetTasks) { this.targetTasks = targetTasks; }
}
