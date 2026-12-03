package model;

public class Question {
    // 문제 은행 정보
    private String questionId;
    private String subject;
    private String unit;     // 단원 정보
    private String content;  // 문제 내용

    // 오답 기록 정보 (학생의 오답으로 등록된 경우에만 사용)
    private String studentId;
    private String wrongDate;
    private boolean resolved;

    public Question() {}

    public Question(String questionId, String unit) {
        this.questionId = questionId;
        this.unit = unit;
    }

    public Question(String questionId, String subject, String unit, String content) {
        this.questionId = questionId;
        this.subject = subject;
        this.unit = unit;
        this.content = content;
    }

    /** 문제 은행의 문제를 특정 학생의 오답 기록으로 복사 */
    public Question copyFor(String studentId, String wrongDate) {
        Question q = new Question(questionId, subject, unit, content);
        q.studentId = studentId;
        q.wrongDate = wrongDate;
        q.resolved = false;
        return q;
    }

    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getWrongDate() { return wrongDate; }
    public void setWrongDate(String wrongDate) { this.wrongDate = wrongDate; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }

    @Override
    public String toString() {
        return questionId + "  |  " + unit + "  |  " + content;
    }
}