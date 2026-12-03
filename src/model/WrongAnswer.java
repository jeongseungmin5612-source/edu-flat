package model;

/**
 * 학생이 틀린 문제 1건 (오답 노트)
 */
public class WrongAnswer {
    private int id;
    private String studentId;
    private String subject;
    private String unit;      // 단원
    private String question;  // 문제 내용
    private String date;      // yyyy-MM-dd
    private boolean resolved; // 다시 풀어서 해결했는지

    public WrongAnswer() {}

    public WrongAnswer(int id, String studentId, String subject, String unit, String question, String date) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.unit = unit;
        this.question = question;
        this.date = date;
        this.resolved = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
}