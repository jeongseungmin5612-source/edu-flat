package controller;

import model.Chart;
import model.Goal;
import model.Question;
import model.Report;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 취약점 분석 및 데이터 기반 학습 목표 관리를 담당하는 컨트롤러 클래스
 */
public class AnalysisManager {

    private final Database db = Database.getInstance();

    // =========================================================
    // 취약점 분석
    // =========================================================

    /**
     * 학생의 오답 데이터(문제 은행의 단원 정보 포함)를 분석하여 취약 과목 및 문제 유형이 담긴 Report 를 반환
     * - 아직 해결하지 못한(미해결) 오답만 집계
     * - 취약 과목: 미해결 오답이 가장 많은 과목
     * - 취약 유형(단원): 그 과목 안에서 미해결 오답이 가장 많은 단원
     */
    public Report analyzeVulnerability(String studentId, List<Question> wrongAnswers) {
        Report report = new Report();

        Map<String, Integer> subjectCounts = new LinkedHashMap<>();
        List<Question> open = new ArrayList<>();
        if (wrongAnswers != null) {
            for (Question q : wrongAnswers) {
                if (q.isResolved()) continue;
                open.add(q);
                subjectCounts.merge(q.getSubject(), 1, Integer::sum);
            }
        }
        report.setUnresolved(open.size());

        if (open.isEmpty()) {
            boolean noData = (wrongAnswers == null || wrongAnswers.isEmpty());
            report.setVulnerableSubject("None");
            report.setVulnerableType("No unresolved wrong answers");
            report.setRecommendation(noData
                    ? "No wrong-answer data yet. Add problems in the Wrong Answers tab."
                    : "All wrong answers are resolved. Great job!");
            return report;
        }

        String topSubject = maxKey(subjectCounts);

        Map<String, Integer> unitCounts = new LinkedHashMap<>();
        Map<String, Integer> topSubjectUnits = new LinkedHashMap<>();
        for (Question q : open) {
            unitCounts.merge(q.getUnit(), 1, Integer::sum);
            if (Objects.equals(q.getSubject(), topSubject)) {
                topSubjectUnits.merge(q.getUnit(), 1, Integer::sum);
            }
        }
        String topUnit = maxKey(topSubjectUnits);

        // 차트용: 많은 순 정렬
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(unitCounts.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());
        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entries) sorted.put(e.getKey(), e.getValue());

        report.setVulnerableSubject(topSubject);
        report.setVulnerableType(topUnit);
        report.setUnitCounts(sorted);
        report.setRecommendation(String.format(
                "Focus on %s - %s (%d unresolved). Re-solve them and mark each as resolved.",
                topSubject, topUnit, topSubjectUnits.get(topUnit)));

        System.out.println("=== 취약점 분석 리포트 생성 ===");
        System.out.println("Student: " + studentId);
        System.out.println("Vulnerable Subject: " + topSubject);
        System.out.println("Vulnerable Type: " + topUnit);
        return report;
    }

    /**
     * 단원별 미해결 오답 수 가로 막대 그래프 (report 가 null 이면 '분석 실행' 안내만 표시)
     * - 가로 막대: 긴 단원명이 잘리지 않고 읽힌다
     * - 가장 취약한 단원(맨 위)은 빨간색, 나머지는 주황색
     */
    public Chart generateWrongAnswerChart(Report report) {
        Chart chart = new Chart();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (report != null) {
            for (Map.Entry<String, Integer> e : report.getUnitCounts().entrySet()) {
                dataset.addValue(e.getValue(), "Unresolved", e.getKey());
            }
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Unresolved Wrong Answers by Unit", null, "Count",
                dataset, PlotOrientation.HORIZONTAL, false, true, false);

        barChart.setBackgroundPaint(Color.WHITE);
        barChart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));

        CategoryPlot plot = barChart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(228, 231, 237));
        plot.setDomainGridlinesVisible(false);
        plot.setOutlineVisible(false);
        plot.setNoDataMessage(report == null
                ? "Click 'Run Vulnerability Analysis' to see the result"
                : "No unresolved wrong answers");
        plot.setNoDataMessageFont(new Font("SansSerif", Font.PLAIN, 14));

        // 단원명(세로축): 길면 여러 줄로 나뉘어 표시
        CategoryAxis unitAxis = plot.getDomainAxis();
        unitAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 13));
        unitAxis.setMaximumCategoryLabelWidthRatio(0.55f);
        unitAxis.setCategoryMargin(0.35);
        unitAxis.setLowerMargin(0.03);
        unitAxis.setUpperMargin(0.03);

        // 개수(가로축): 정수 눈금만
        NumberAxis countAxis = (NumberAxis) plot.getRangeAxis();
        countAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        countAxis.setUpperMargin(0.15);
        countAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        countAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 12));

        BarRenderer renderer = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int column) {
                // 정렬되어 있으므로 0번째가 가장 취약한 단원
                return column == 0 ? new Color(229, 57, 53) : new Color(255, 167, 38);
            }
        };
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.2);
        renderer.setSeriesItemLabelsVisible(0, true);
        renderer.setSeriesItemLabelGenerator(0, new StandardCategoryItemLabelGenerator());
        renderer.setSeriesItemLabelFont(0, new Font("SansSerif", Font.BOLD, 13));
        plot.setRenderer(renderer);

        chart.setChartData(barChart);
        return chart;
    }

    // =========================================================
    // 학습 목표
    // =========================================================

    /** 취약점 리포트를 바탕으로 적합한 학습 목표를 자동 추천 (기한은 2주 뒤) */
    public Goal recommendGoal(Report report) {
        String deadline = LocalDate.now().plusDays(14).toString();
        if (report == null || report.getUnresolved() == 0) {
            return new Goal("Solve 5 new practice problems", 5, deadline);
        }
        int target = report.getUnitCounts().getOrDefault(report.getVulnerableType(), 1);
        return new Goal("Resolve " + report.getVulnerableSubject() + " - "
                + report.getVulnerableType() + " wrong answers", Math.max(1, target), deadline);
    }

    /**
     * 설정된 학습 목표에 대해 달성 진행률(%)을 계산 (0.0 ~ 100.0)
     * 100% 달성 시 축하 알림 이벤트를 발생시킨다.
     */
    public double updateGoalProgress(String studentId, Goal currentGoal, int completedTasks) {
        if (currentGoal == null || currentGoal.getTargetTasks() <= 0) {
            return 0.0;
        }

        double progress = ((double) completedTasks / currentGoal.getTargetTasks()) * 100.0;
        if (progress < 0.0) progress = 0.0;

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
        System.out.println("\n[EVENT TRIGGERED] " + studentId + " 학생이 목표를 달성했습니다! (" + goalName + ")");
    }

    public Goal getGoal(String studentId) {
        return db.getGoal(studentId);
    }

    public void saveGoal(String studentId, Goal goal) {
        db.setGoal(studentId, goal);
    }

    // =========================================================
    // 문제 은행 / 오답 관리
    // =========================================================

    /** subject 가 null 이면 전체 문제 */
    public List<Question> getQuestionBank(String subject) {
        return db.getBank(subject);
    }

    /** 문제 은행에 새 문제 등록. 단원/내용이 비어 있으면 null */
    public Question addBankQuestion(String subject, String unit, String content) {
        if (unit == null || unit.trim().isEmpty() || content == null || content.trim().isEmpty()) {
            return null;
        }
        return db.addBankQuestion(subject, unit.trim(), content.trim());
    }

    /** 학생의 오답 목록 (최신순) */
    public List<Question> getWrongAnswers(String studentId) {
        return db.getWrongAnswers(studentId);
    }

    /** 학생의 오답 등록. 이미 등록된 문제면 null */
    public Question addWrongAnswer(String studentId, String questionId, String date) {
        return db.addWrongAnswer(studentId, questionId, date);
    }

    public void setResolved(Question wrongAnswer, boolean resolved) {
        wrongAnswer.setResolved(resolved);
    }

    public void removeWrongAnswer(Question wrongAnswer) {
        db.removeWrongAnswer(wrongAnswer);
    }

    private String maxKey(Map<String, Integer> map) {
        String best = null;
        int bestVal = -1;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (e.getValue() > bestVal) {
                best = e.getKey();
                bestVal = e.getValue();
            }
        }
        return best;
    }
}