package model;

/**
 * 시험 1회분의 성적 기록
 */
public class ExamRecord {
    private String studentId;
    private String date;     // yyyy-MM-dd
    private String subject;
    private int score;
    private String term;
    private String note;

    public ExamRecord() {}

    public ExamRecord(String studentId, String date, String subject, int score, String term, String note) {
        this.studentId = studentId;
        this.date = date;
        this.subject = subject;
        this.score = score;
        this.term = term;
        this.note = note;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}