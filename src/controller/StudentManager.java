package controller;

import model.Student;

import java.util.List;

/**
 * 학생 정보를 관리하는 컨트롤러 클래스
 */
public class StudentManager {

    private final Database db = Database.getInstance();

    /**
     * 특정 학생의 인적사항, 출결 상태, 과제 제출 여부를 통합 데이터베이스에 업데이트
     * 필수 입력값이 누락되었으면 false, 저장에 성공하면 true
     */
    public boolean updateStudentProfile(String studentId, Object personalInfo, boolean attendance, boolean assignment) {
        if (studentId == null || studentId.trim().isEmpty()
                || personalInfo == null || personalInfo.toString().trim().isEmpty()) {
            System.err.println("[Error] 필수 정보(학생 ID 또는 인적사항)가 누락되었습니다.");
            return false;
        }
        Student s = db.findStudent(studentId);
        if (s == null) {
            System.err.println("[Error] 존재하지 않는 학생입니다: " + studentId);
            return false;
        }

        s.setPersonalInfo(personalInfo.toString().trim());
        s.setPresent(attendance);
        s.setAssignmentSubmitted(assignment);

        System.out.println("=== 데이터베이스 업데이트 시작 ===");
        System.out.println("Target Student ID: " + studentId);
        System.out.println("Personal Info: " + personalInfo);
        System.out.println("Attendance: " + (attendance ? "Present" : "Absent"));
        System.out.println("Assignment Submitted: " + (assignment ? "Yes" : "No"));
        System.out.println("=================================");
        System.out.println("데이터베이스 업데이트가 완료되었습니다.");
        return true;
    }

    /**
     * 새로운 학생을 시스템에 추가
     */
    public boolean addStudent(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.err.println("[Error] 학생 이름이 유효하지 않습니다.");
            return false;
        }
        Student s = db.addStudent(name.trim());
        System.out.println("[StudentManager] 새로운 학생 추가 완료: " + s.getName() + " (" + s.getStudentId() + ")");
        return true;
    }

    /**
     * 기존 학생을 시스템에서 삭제 (성적/오답/목표 기록도 함께 삭제)
     */
    public boolean removeStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        boolean ok = db.removeStudent(studentId);
        if (ok) System.out.println("[StudentManager] 학생 정보 삭제 완료: " + studentId);
        return ok;
    }

    public List<Student> getStudents() {
        return db.getStudents();
    }

    public Student findStudent(String studentId) {
        return db.findStudent(studentId);
    }
}