package controller;

import model.Chart;
import model.Grade;
import model.Statistics;
import model.Student;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 성적 입력, 통계 계산(Calculator 역할), 성적 추이 그래프 생성을 담당하는 컨트롤러
 */
public class GradeManager {

    public static final String ALL_SUBJECTS = "All Subjects";

    private final Database db = Database.getInstance();

    private static final Color[] PALETTE = {
            new Color(63, 81, 181),   // 파랑
            new Color(0, 150, 136),   // 청록
            new Color(244, 81, 30),   // 주황
            new Color(142, 36, 170),  // 보라
            new Color(120, 144, 156)
    };

    // =========================================================
    // 시험 / 성적 입력
    // =========================================================

    /** 새 시험 항목 생성. 이름이 중복이면 null, 성공하면 examId 반환 */
    public String createExam(String examName, String date) {
        if (examName == null || examName.trim().isEmpty() || date == null || date.trim().isEmpty()) {
            return null;
        }
        return db.createExam(examName.trim(), date.trim());
    }

    /** 점수는 0~100 정수만 허용 */
    public static boolean isValidScore(int score) {
        return score >= 0 && score <= 100;
    }

    /**
     * 한 시험에 대해 학생들의 과목별 점수를 저장하고, 학생별 통계(총점/평균/등수)를 계산해 반환
     *
     * @param examId 시험 ID
     * @param scores studentId -> 그 학생의 과목별 Grade 리스트 (빈 리스트면 해당 시험 성적 삭제)
     * @return studentId -> Statistics. 유효하지 않은 점수가 있으면 아무것도 저장하지 않고 null
     */
    public Map<String, Statistics> saveGrades(String examId, Map<String, List<Grade>> scores) {
        String date = (examId == null) ? null : db.getExamDate(examId);
        if (date == null || scores == null) {
            System.err.println("[Error] 존재하지 않는 시험입니다.");
            return null;
        }
        for (List<Grade> list : scores.values()) {
            for (Grade g : list) {
                if (!isValidScore(g.getScore())) {
                    System.err.println("[Error] 유효하지 않은 점수입니다: " + g.getScore());
                    return null;
                }
            }
        }

        // 1) 데이터베이스 업데이트 (등수는 반 전체 성적이 필요하므로 먼저 저장)
        for (Map.Entry<String, List<Grade>> e : scores.entrySet()) {
            for (Grade g : e.getValue()) {
                g.setStudentId(e.getKey());
                g.setExamId(examId);
                g.setDate(date);
            }
            db.replaceExamGrades(examId, e.getKey(), e.getValue());
        }

        // 2) 통계 계산
        Map<String, Statistics> result = new LinkedHashMap<>();
        for (String studentId : scores.keySet()) {
            List<Grade> saved = db.getExamGrades(examId, studentId);
            if (saved.isEmpty()) continue;
            result.put(studentId, calculateGradeStats(examId, saved));
        }
        return result;
    }

    /**
     * 교사가 입력한 학생의 점수 리스트를 바탕으로 총점, 평균, 반 내 등수를 자동 계산
     * (등수는 같은 시험에서 총점이 더 높은 학생 수 + 1)
     *
     * @param examId 시험의 고유 ID
     * @param gradeList 한 학생의 과목별 점수 리스트
     * @return 계산된 총점, 평균, 등수 정보가 담긴 Statistics 객체
     */
    public Statistics calculateGradeStats(String examId, List<Grade> gradeList) {
        return compute(examId, gradeList, true);
    }

    /** 로그 없이 통계만 조회 (화면 갱신용) */
    public Statistics getStatistics(String examId, String studentId) {
        return compute(examId, db.getExamGrades(examId, studentId), false);
    }

    private Statistics compute(String examId, List<Grade> gradeList, boolean log) {
        Statistics stats = new Statistics();

        if (gradeList == null || gradeList.isEmpty()) {
            if (log) System.err.println("[Warning] 점수 리스트가 비어있습니다. 통계 계산을 생략합니다.");
            return stats;
        }

        int totalScore = 0;
        for (Grade grade : gradeList) {
            totalScore += grade.getScore();
        }
        double average = (double) totalScore / gradeList.size();

        stats.setTotalScore(totalScore);
        stats.setAverage(average);

        String studentId = gradeList.get(0).getStudentId();
        if (studentId != null) {
            int rank = 1;
            for (Map.Entry<String, Integer> e : db.getExamTotals(examId).entrySet()) {
                if (!e.getKey().equals(studentId) && e.getValue() > totalScore) rank++;
            }
            stats.setRank(rank);
        }

        if (log) {
            System.out.println("=== 통계 계산 완료 (Exam: " + examId + ", Student: " + studentId + ") ===");
            System.out.println("Total Score: " + totalScore);
            System.out.printf("Average: %.2f  Rank: %d\n", average, stats.getRank());
        }
        return stats;
    }

    public int getParticipantCount(String examId) {
        return db.getExamTotals(examId).size();
    }

    // =========================================================
    // 조회용
    // =========================================================
    public List<String> getExamIds() {
        return db.getExamIds();
    }

    public String getExamDate(String examId) {
        return db.getExamDate(examId);
    }

    public List<Grade> getExamGrades(String examId, String studentId) {
        return db.getExamGrades(examId, studentId);
    }

    /** 학생의 전체 성적 (날짜 오름차순) */
    public List<Grade> getGradeHistory(String studentId) {
        return db.getGrades(studentId);
    }

    /** 학생이 성적을 가진 가장 최근 시험. 없으면 null */
    public String getLatestExamId(String studentId) {
        List<String> ids = db.getExamIds();
        for (int i = ids.size() - 1; i >= 0; i--) {
            if (!db.getExamGrades(ids.get(i), studentId).isEmpty()) return ids.get(i);
        }
        return null;
    }

    /** 과목별 평균 점수 */
    public Map<String, Double> calculateSubjectAverages(String studentId) {
        Map<String, double[]> acc = new LinkedHashMap<>();
        for (Grade g : db.getGrades(studentId)) {
            double[] v = acc.computeIfAbsent(g.getSubject(), k -> new double[2]);
            v[0] += g.getScore();
            v[1] += 1;
        }
        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, double[]> e : acc.entrySet()) {
            result.put(e.getKey(), e.getValue()[0] / e.getValue()[1]);
        }
        return result;
    }

    /** 학기 문자열: 3~8월 = Spring, 9~2월 = Fall */
    public static String termOf(String date) {
        int y = Integer.parseInt(date.substring(0, 4));
        int m = Integer.parseInt(date.substring(5, 7));
        if (m >= 3 && m <= 8) return "Spring " + y;
        return "Fall " + (m <= 2 ? y - 1 : y);
    }

    // =========================================================
    // 성적 추이 그래프
    // =========================================================

    /** 데이터베이스에서 학생의 과거 성적을 불러와 전체 과목 선 그래프(Chart)를 생성 */
    public Chart generateGradeTrendChart(String studentId) {
        return generateGradeTrendChart(studentId, ALL_SUBJECTS);
    }

    /**
     * 시험별 성적 변화를 보여주는 선 그래프 생성
     * - X축: 시험 (날짜순), Y축: 점수 범위에 맞게 확대
     * - 한 과목만 선택하면 점수 라벨과 평균 점선 표시
     * - 데이터가 없으면 안내 메시지 표시
     */
    public Chart generateGradeTrendChart(String studentId, String subjectFilter) {
        Chart chart = new Chart();
        final boolean single = subjectFilter != null && !ALL_SUBJECTS.equals(subjectFilter);

        // 1. 데이터셋 구성
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int min = 100, max = 0, count = 0;
        double sum = 0;
        for (Grade g : db.getGrades(studentId)) {
            if (single && !g.getSubject().equals(subjectFilter)) continue;
            dataset.addValue(g.getScore(), g.getSubject(), g.getExamId());
            min = Math.min(min, g.getScore());
            max = Math.max(max, g.getScore());
            sum += g.getScore();
            count++;
        }

        // 2. 차트 생성
        Student st = db.findStudent(studentId);
        String who = (st == null) ? studentId : st.getName();
        String title = (single ? subjectFilter : "All Subjects") + " Trend - " + who;
        JFreeChart lineChart = ChartFactory.createLineChart(
                title, "Exam", "Grade", dataset, PlotOrientation.VERTICAL, true, true, false);

        // 3. 스타일
        lineChart.setBackgroundPaint(Color.WHITE);
        lineChart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));
        if (lineChart.getLegend() != null) {
            lineChart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 13));
        }

        CategoryPlot plot = lineChart.getCategoryPlot();
        Color grid = new Color(228, 231, 237);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(grid);
        plot.setDomainGridlinesVisible(true);
        plot.setDomainGridlinePaint(grid);
        plot.setOutlineVisible(false);
        plot.setNoDataMessage("No grade data yet. Add grades in the Grade Input tab.");
        plot.setNoDataMessageFont(new Font("SansSerif", Font.PLAIN, 14));

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        xAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 12));

        // Y축: 점수 범위에 맞춰 확대 (예: 65 ~ 100)
        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        yAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 12));
        if (count > 0) {
            int lo = Math.max(0, ((min - 5) / 5) * 5);
            int hi = Math.min(100, ((max + 5 + 4) / 5) * 5);
            if (hi - lo < 10) lo = Math.max(0, hi - 10);
            yAxis.setRange(lo, hi);
            yAxis.setAutoTickUnitSelection(false);
            yAxis.setTickUnit(new NumberTickUnit(hi - lo <= 40 ? 5 : 10));
        }

        // 선/점 스타일 (과목마다 항상 같은 색)
        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        double size = single ? 10 : 8;
        Shape dot = new Ellipse2D.Double(-size / 2, -size / 2, size, size);
        for (int i = 0; i < dataset.getRowCount(); i++) {
            String subject = (String) dataset.getRowKey(i);
            int colorIdx = 0;
            for (int k = 0; k < Database.SUBJECTS.length; k++) {
                if (Database.SUBJECTS[k].equals(subject)) colorIdx = k;
            }
            renderer.setSeriesPaint(i, PALETTE[colorIdx % PALETTE.length]);
            renderer.setSeriesStroke(i, new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            renderer.setSeriesShape(i, dot);
            renderer.setSeriesShapesVisible(i, true);
            renderer.setSeriesShapesFilled(i, true);
            if (single) {
                renderer.setSeriesItemLabelsVisible(i, true);
                renderer.setSeriesItemLabelGenerator(i, new StandardCategoryItemLabelGenerator());
                renderer.setSeriesItemLabelFont(i, new Font("SansSerif", Font.BOLD, 12));
            }
        }

        // 한 과목 선택 시 평균 점선
        if (single && count > 0) {
            double avg = sum / count;
            ValueMarker marker = new ValueMarker(avg);
            marker.setPaint(new Color(130, 130, 130));
            marker.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 4f}, 0f));
            marker.setLabel(String.format("Avg %.1f", avg));
            marker.setLabelFont(new Font("SansSerif", Font.PLAIN, 12));
            marker.setLabelPaint(new Color(100, 100, 100));
            plot.addRangeMarker(marker);
        }

        // 4. Chart 객체에 래핑하여 반환
        chart.setChartData(lineChart);
        return chart;
    }
}