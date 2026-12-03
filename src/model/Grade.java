package model;

public class Grade {
    private String studentId;
    private String examId;
    private String subject;
    private int score;
    private String date; // yyyy-MM-dd (시험 날짜)

    public Grade() {}

    public Grade(String subject, int score) {
        this.subject = subject;
        this.score = score;
    }

    public Grade(String studentId, String examId, String subject, int score, String date) {
        this.studentId = studentId;
        this.examId = examId;
        this.subject = subject;
        this.score = score;
        this.date = date;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getExamId() { return examId; }
    public void setExamId(String examId) { this.examId = examId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}