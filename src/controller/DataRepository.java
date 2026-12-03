package controller;

import model.ExamRecord;
import model.Student;
import model.WrongAnswer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * 학생/성적/오답 데이터를 메모리에 보관하는 저장소 (나중에 DB로 교체하기 쉬운 구조)
 */
public class DataRepository {

    public static final String[] SUBJECTS = {"Mathematics", "Science", "English", "History"};

    private static final DataRepository INSTANCE = new DataRepository();

    public static DataRepository getInstance() {
        return INSTANCE;
    }

    private final List<Student> students = new ArrayList<>();
    private final List<ExamRecord> records = new ArrayList<>();
    private final List<WrongAnswer> wrongAnswers = new ArrayList<>();
    private int nextStudentNo = 1;
    private int nextWrongId = 1;

    private DataRepository() {
        seed();
    }

    // =========================================================
    // 학생
    // =========================================================
    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public Student findStudent(String studentId) {
        for (Student s : students) {
            if (s.getStudentId().equals(studentId)) return s;
        }
        return null;
    }

    public Student addStudent(String name) {
        Student s = new Student(String.format("S%03d", nextStudentNo++), name);
        students.add(s);
        return s;
    }

    public boolean removeStudent(String studentId) {
        boolean removed = students.removeIf(s -> s.getStudentId().equals(studentId));
        records.removeIf(r -> r.getStudentId().equals(studentId));
        wrongAnswers.removeIf(w -> w.getStudentId().equals(studentId));
        return removed;
    }

    // =========================================================
    // 성적
    // =========================================================
    /** 날짜 오름차순으로 정렬된 성적 기록 */
    public List<ExamRecord> getRecords(String studentId) {
        List<ExamRecord> result = new ArrayList<>();
        for (ExamRecord r : records) {
            if (r.getStudentId().equals(studentId)) result.add(r);
        }
        result.sort(Comparator.comparing(ExamRecord::getDate));
        return result;
    }

    public void addRecord(ExamRecord record) {
        records.add(record);
    }

    /** 날짜(yyyy-MM-dd)로 학기 문자열 계산: 3~8월 = Spring, 9~2월 = Fall */
    public static String termOf(String date) {
        int y = Integer.parseInt(date.substring(0, 4));
        int m = Integer.parseInt(date.substring(5, 7));
        if (m >= 3 && m <= 8) return "Spring " + y;
        return "Fall " + (m <= 2 ? y - 1 : y);
    }

    // =========================================================
    // 오답
    // =========================================================
    /** 최신 날짜 순으로 정렬된 오답 목록 */
    public List<WrongAnswer> getWrongAnswers(String studentId) {
        List<WrongAnswer> result = new ArrayList<>();
        for (WrongAnswer w : wrongAnswers) {
            if (w.getStudentId().equals(studentId)) result.add(w);
        }
        result.sort((a, b) -> {
            int c = b.getDate().compareTo(a.getDate());
            return c != 0 ? c : Integer.compare(b.getId(), a.getId());
        });
        return result;
    }

    public WrongAnswer addWrongAnswer(String studentId, String subject, String unit, String question, String date) {
        WrongAnswer w = new WrongAnswer(nextWrongId++, studentId, subject, unit, question, date);
        wrongAnswers.add(w);
        return w;
    }

    public void setResolved(int wrongAnswerId, boolean resolved) {
        for (WrongAnswer w : wrongAnswers) {
            if (w.getId() == wrongAnswerId) {
                w.setResolved(resolved);
                return;
            }
        }
    }

    public void removeWrongAnswer(int wrongAnswerId) {
        wrongAnswers.removeIf(w -> w.getId() == wrongAnswerId);
    }

    // =========================================================
    // 샘플 데이터
    // =========================================================
    private void seed() {
        Student emma = addStudent("Emma Johnson");
        emma.setPersonalInfo("Emma Johnson (10th Grade, Class A)");
        addStudent("Liam Smith");
        addStudent("Olivia Brown");
        addStudent("Noah Williams");

        String[] dates = {"2024-09-15", "2024-10-20", "2024-12-10", "2025-03-12", "2025-04-23"};

        // Emma: 과목별 성적 변화가 눈에 띄도록 설계
        int[][] emmaScores = {
                {78, 82, 86, 84, 92},  // Mathematics (상승)
                {80, 83, 79, 85, 88},  // Science (완만한 상승)
                {90, 87, 85, 83, 85},  // English (하락 후 회복)
                {72, 70, 74, 75, 78}   // History (낮지만 상승)
        };
        for (int i = 0; i < SUBJECTS.length; i++) {
            for (int j = 0; j < dates.length; j++) {
                String d = LocalDate.parse(dates[j]).plusDays(i * 2L).toString();
                addRecord(new ExamRecord("S001", d, SUBJECTS[i], emmaScores[i][j], termOf(d), "-"));
            }
        }

        // 나머지 학생: 난수 기반 샘플
        Random rnd = new Random(7);
        int[] bases = {75, 88, 68};
        for (int s = 1; s < students.size(); s++) {
            String sid = students.get(s).getStudentId();
            for (int i = 0; i < SUBJECTS.length; i++) {
                for (int j = 0; j < dates.length; j++) {
                    String d = LocalDate.parse(dates[j]).plusDays(i * 2L).toString();
                    int score = bases[s - 1] + (rnd.nextInt(15) - 7) + j * 2;
                    score = Math.max(30, Math.min(100, score));
                    addRecord(new ExamRecord(sid, d, SUBJECTS[i], score, termOf(d), "-"));
                }
            }
        }

        // Emma 오답 노트
        addWrongAnswer("S001", "Mathematics", "Geometry (Unit 4)", "Triangle area with two sides and the included angle", "2025-04-23");
        addWrongAnswer("S001", "Mathematics", "Geometry (Unit 4)", "Proof using congruent triangles (SAS)", "2025-04-10");
        addWrongAnswer("S001", "Mathematics", "Geometry (Unit 4)", "Find the radius from an inscribed angle", "2025-03-12").setResolved(true);
        addWrongAnswer("S001", "Mathematics", "Algebra (Unit 2)", "Solve a quadratic equation by completing the square", "2024-12-10").setResolved(true);
        addWrongAnswer("S001", "Science", "Physics (Unit 3)", "Calculate acceleration from a velocity-time graph", "2025-04-20");
        addWrongAnswer("S001", "English", "Grammar (Unit 1)", "Choose the correct perfect tense form", "2025-04-18");
        addWrongAnswer("S001", "History", "Modern Era (Unit 5)", "Order the causes of the industrial revolution", "2025-04-15");
        addWrongAnswer("S001", "History", "Modern Era (Unit 5)", "Match treaties with their years", "2025-03-28").setResolved(true);

        // 다른 학생 오답 몇 건
        addWrongAnswer("S002", "Science", "Chemistry (Unit 2)", "Balance a combustion reaction", "2025-04-20");
        addWrongAnswer("S002", "English", "Reading (Unit 4)", "Infer the author's intention", "2025-04-18");
        addWrongAnswer("S003", "Mathematics", "Algebra (Unit 2)", "Factor a cubic polynomial", "2025-04-23");
    }
}