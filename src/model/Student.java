package model;

public class Student {
    private String studentId;
    private String name;
    private String personalInfo = "";          // 인적사항
    private boolean present = true;            // 출결 (true = Present)
    private boolean assignmentSubmitted = true; // 과제 제출 여부

    public Student() {}

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPersonalInfo() { return personalInfo; }
    public void setPersonalInfo(String personalInfo) { this.personalInfo = personalInfo; }

    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }

    public boolean isAssignmentSubmitted() { return assignmentSubmitted; }
    public void setAssignmentSubmitted(boolean assignmentSubmitted) { this.assignmentSubmitted = assignmentSubmitted; }

    @Override
    public String toString() { return name; }
}