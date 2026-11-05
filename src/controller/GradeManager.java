package controller;

import model.*;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class GradeManager {

    /**
     * 교사가 입력한 학생들의 점수 리스트를 바탕으로 총점, 평균을 계산
     * 
     * @param examId 시험의 고유 ID
     * @param gradeList 학생들의 과목별 점수 리스트
     * @return 계산된 총점, 평균, 등수 정보가 담긴 Statistics 객체
     */
    public Statistics calculateGradeStats(String examId, List<Grade> gradeList) {
        Statistics stats = new Statistics();
        
        if (gradeList == null || gradeList.isEmpty()) {
            System.err.println("[Warning] 점수 리스트가 비어있습니다. 통계 계산을 생략합니다.");
            return stats;
        }

        int totalScore = 0;
        for (Grade grade : gradeList) {
            totalScore += grade.getScore();
        }
        
        double average = (double) totalScore / gradeList.size();

        stats.setTotalScore(totalScore);
        stats.setAverage(average);
        stats.setRank(1); // 등수는 DB 전체 연산이 필요하므로 예시값(1등) 세팅
        
        System.out.println("=== 통계 계산 완료 (Exam: " + examId + ") ===");
        System.out.println("Total Score: " + totalScore);
        System.out.printf("Average: %.2f\n", average);
        
        return stats;
    }

    /**
     * 데이터베이스에서 특정 학생의 과거 성적 기록을 불러와 과목별 성적 변화 흐름을 
     * 직관적으로 확인할 수 있는 선 그래프(Line Chart) 형태의 Chart 객체를 생성
     * 
     * @param studentId 학생의 고유 ID
     * @return 생성된 선 그래프 Chart 객체
     */
    public Chart generateGradeTrendChart(String studentId) {
        Chart chart = new Chart();
        
        // 1. 데이터베이스 조회 시뮬레이션 (과거 성적 데이터)
        System.out.println("=== 과거 성적 데이터 조회 완료 (Student ID: " + studentId + ") ===");
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(86, "Mathematics", "Fall 2024");
        dataset.addValue(78, "History", "Spring 2025");
        dataset.addValue(85, "English", "Spring 2025");
        dataset.addValue(88, "Science", "Spring 2025");
        dataset.addValue(92, "Mathematics", "Spring 2025");

        // 2. JFreeChart 선 그래프 객체 생성
        JFreeChart lineChart = ChartFactory.createLineChart(
            "Grades Trend (" + studentId + ")", // 차트 제목
            "Term",                             // X축 라벨
            "Grade",                            // Y축 라벨
            dataset                             // 데이터셋
        );

        // 3. Chart 객체에 래핑하여 반환
        chart.setChartData(lineChart);
        System.out.println("=== 성적 추이 선 그래프 생성 완료 ===");
        
        return chart;
    }
}