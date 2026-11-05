package model;

public class Question {
    private String questionId;
    private String unit; // 단원 정보

    public Question() {}

    public Question(String questionId, String unit) {
        this.questionId = questionId;
        this.unit = unit;
    }

    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
