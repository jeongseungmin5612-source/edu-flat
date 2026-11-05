package controller;

import model.Goal;
import model.Question;
import model.Report;
import java.util.List;

/**
 * 취약점 분석 및 데이터 기반 학습 목표 관리를 담당하는 컨트롤러 클래스
 */
public class AnalysisManager {

    /**
     * 학생의 오답 데이터를 분석하여 취약 과목 및 문제 유형이 강조된 Report 객체를 반환
     */
    public Report analyzeVulnerability(String studentId, List<Question> wrongAnswers) {
        Report report = new Report();
        
        if (wrongAnswers == null || wrongAnswers.isEmpty()) {
            report.setVulnerableSubject("없음");
            report.setVulnerableType("오답 데이터가 없습니다.");
            return report;
        }

        String mostVulnerableUnit = wrongAnswers.get(0).getUnit();
        
        report.setVulnerableSubject("Mathematics"); // 예시 과목
        report.setVulnerableType(mostVulnerableUnit);
        
        System.out.println("=== 취약점 분석 리포트 생성 ===");
        System.out.println("Student: " + studentId);
        System.out.println("Vulnerable Subject: " + report.getVulnerableSubject());
        System.out.println("Vulnerable Type: " + report.getVulnerableType());

        return report;
    }

    /**
     * 설정된 학습 목표에 대해 달성 진행률을 계산
     */
    public double updateGoalProgress(String studentId, Goal currentGoal, int completedTasks) {
        if (currentGoal == null || currentGoal.getTargetTasks() <= 0) {
            return 0.0;
        }
        
        double progress = ((double) completedTasks / currentGoal.getTargetTasks()) * 100.0;
        
        if (progress >= 100.0) {
            progress = 100.0;
            triggerCongratulationAlert(studentId, currentGoal.getGoalName());
        }
        return progress;
    }

    /**
     * 100% 달성 시 호출되는 알림 이벤트 트리거 메서드
     */
    private void triggerCongratulationAlert(String studentId, String goalName) {
        System.out.println("\n[EVENT TRIGGERED] " + studentId + " 학생이 목표를 달성했습니다!");
    }
}
