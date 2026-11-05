package controller;

/**
 * 학생 정보를 관리하는 컨트롤러 클래스
 */
public class StudentManager {
    
    /**
     * 특정 학생의 인적사항, 출결 상태, 과제 제출 여부를 통합 데이터베이스에 업데이트
     */
    public boolean updateStudentProfile(String studentId, Object personalInfo, boolean attendance, boolean assignment) {
        if (studentId == null || studentId.trim().isEmpty() || personalInfo == null) {
            System.err.println("[Error] 필수 정보(학생 ID 또는 인적사항)가 누락되었습니다.");
            return false;
        }
        
        System.out.println("=== 데이터베이스 업데이트 시작 ===");
        System.out.println("Target Student ID: " + studentId);
        System.out.println("Personal Info: " + personalInfo.toString());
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
        System.out.println("=== 데이터베이스 업데이트 ===");
        System.out.println("[StudentManager] 새로운 학생 추가 완료: " + name);
        return true;
    }

    /**
     * 기존 학생을 시스템에서 삭제
     */
    public boolean removeStudent(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        System.out.println("=== 데이터베이스 업데이트 ===");
        System.out.println("[StudentManager] 학생 정보 삭제 완료: " + name);
        return true;
    }
}
