package controller;

import model.Goal;
import model.Grade;
import model.Question;
import model.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 시퀀스 다이어그램의 Database 역할을 하는 메모리 저장소
 * (나중에 파일/DB로 교체할 때 이 클래스만 바꾸면 되도록 구성)
 */
public final class Database {

    public static final String[] SUBJECTS = {"Mathematics", "Science", "English", "History"};

    private static final Database INSTANCE = new Database();

    public static Database getInstance() {
        return INSTANCE;
    }

    private final List<Student> students = new ArrayList<>();
    private final Map<String, String> exams = new LinkedHashMap<>(); // examId -> 날짜
    private final List<Grade> grades = new ArrayList<>();
    private final List<Question> bank = new ArrayList<>();           // 문제 은행
    private final List<Question> wrongAnswers = new ArrayList<>();   // 학생별 오답 기록
    private final Map<String, Goal> goals = new HashMap<>();         // studentId -> 목표
    private int nextStudentNo = 1;
    private int nextQuestionNo = 1;

    private Database() {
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
        grades.removeIf(g -> studentId.equals(g.getStudentId()));
        wrongAnswers.removeIf(w -> studentId.equals(w.getStudentId()));
        goals.remove(studentId);
        return removed;
    }

    // =========================================================
    // 시험 / 성적
    // =========================================================
    /** 새 시험 생성. 같은 이름이 있으면 null */
    public String createExam(String name, String date) {
        if (exams.containsKey(name)) return null;
        exams.put(name, date);
        return name;
    }

    /** 날짜 오름차순으로 정렬된 시험 ID 목록 */
    public List<String> getExamIds() {
        List<String> ids = new ArrayList<>(exams.keySet());
        ids.sort(Comparator.comparing(exams::get));
        return ids;
    }

    public String getExamDate(String examId) {
        return exams.get(examId);
    }

    /** 한 시험에서 한 학생의 성적을 통째로 교체 (비어 있는 리스트면 삭제) */
    public void replaceExamGrades(String examId, String studentId, List<Grade> list) {
        grades.removeIf(g -> examId.equals(g.getExamId()) && studentId.equals(g.getStudentId()));
        grades.addAll(list);
    }

    /** 학생의 전체 성적 (시험 날짜 오름차순) */
    public List<Grade> getGrades(String studentId) {
        List<Grade> result = new ArrayList<>();
        for (Grade g : grades) {
            if (studentId.equals(g.getStudentId())) result.add(g);
        }
        result.sort(Comparator.comparing(Grade::getDate));
        return result;
    }

    public List<Grade> getExamGrades(String examId, String studentId) {
        List<Grade> result = new ArrayList<>();
        for (Grade g : grades) {
            if (examId.equals(g.getExamId()) && studentId.equals(g.getStudentId())) result.add(g);
        }
        return result;
    }

    /** 한 시험에서 학생별 총점 (등수 계산용) */
    public Map<String, Integer> getExamTotals(String examId) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (Grade g : grades) {
            if (examId.equals(g.getExamId())) totals.merge(g.getStudentId(), g.getScore(), Integer::sum);
        }
        return totals;
    }

    // =========================================================
    // 문제 은행
    // =========================================================
    public Question addBankQuestion(String subject, String unit, String content) {
        Question q = new Question(String.format("Q%03d", nextQuestionNo++), subject, unit, content);
        bank.add(q);
        return q;
    }

    /** subject 가 null 이면 전체 */
    public List<Question> getBank(String subject) {
        List<Question> result = new ArrayList<>();
        for (Question q : bank) {
            if (subject == null || subject.equals(q.getSubject())) result.add(q);
        }
        return result;
    }

    public Question findBankQuestion(String questionId) {
        for (Question q : bank) {
            if (q.getQuestionId().equals(questionId)) return q;
        }
        return null;
    }

    // =========================================================
    // 오답
    // =========================================================
    /** 문제 은행의 문제를 학생의 오답으로 등록. 문제가 없거나 이미 등록되어 있으면 null */
    public Question addWrongAnswer(String studentId, String questionId, String date) {
        Question base = findBankQuestion(questionId);
        if (base == null) return null;
        for (Question w : wrongAnswers) {
            if (studentId.equals(w.getStudentId()) && questionId.equals(w.getQuestionId())) return null;
        }
        Question w = base.copyFor(studentId, date);
        wrongAnswers.add(w);
        return w;
    }

    /** 최신 날짜 순으로 정렬된 학생의 오답 목록 */
    public List<Question> getWrongAnswers(String studentId) {
        List<Question> result = new ArrayList<>();
        for (Question w : wrongAnswers) {
            if (studentId.equals(w.getStudentId())) result.add(w);
        }
        result.sort((a, b) -> {
            int c = b.getWrongDate().compareTo(a.getWrongDate());
            return c != 0 ? c : b.getQuestionId().compareTo(a.getQuestionId());
        });
        return result;
    }

    public void removeWrongAnswer(Question q) {
        wrongAnswers.remove(q);
    }

    // =========================================================
    // 학습 목표
    // =========================================================
    public Goal getGoal(String studentId) {
        return goals.get(studentId);
    }

    public void setGoal(String studentId, Goal goal) {
        goals.put(studentId, goal);
    }

    // =========================================================
    // 샘플 데이터
    // =========================================================
    private void seed() {
        String[] names = {"Emma Johnson", "Liam Smith", "Olivia Brown", "Noah Williams", "Ava Jones",
                "Elijah Miller", "Sophia Davis", "Mason Garcia", "Isabella Rodriguez", "Lucas Martinez"};
        for (String n : names) {
            Student s = addStudent(n);
            s.setPersonalInfo(n + " (10th Grade, Class A)");
        }

        String[][] examList = {
                {"2024-09 Quiz", "2024-09-15"},
                {"2024-10 Midterm", "2024-10-20"},
                {"2024-12 Final", "2024-12-10"},
                {"2025-03 Quiz", "2025-03-12"},
                {"2025-04 Midterm", "2025-04-23"}
        };
        for (String[] e : examList) createExam(e[0], e[1]);

        // Emma: 과목별 변화가 뚜렷하도록 직접 설계
        int[][] emma = {
                {78, 82, 86, 84, 92},  // Mathematics (상승)
                {80, 83, 79, 85, 88},  // Science (완만한 상승)
                {90, 87, 85, 83, 85},  // English (하락 후 회복)
                {72, 70, 74, 75, 78}   // History (낮지만 상승)
        };
        Random rnd = new Random(7);
        for (int s = 0; s < students.size(); s++) {
            String sid = students.get(s).getStudentId();
            int base = 65 + (s * 7) % 25;
            for (int e = 0; e < examList.length; e++) {
                for (int sub = 0; sub < SUBJECTS.length; sub++) {
                    int score = (s == 0)
                            ? emma[sub][e]
                            : Math.max(40, Math.min(100, base + rnd.nextInt(13) - 6 + e * 2 - sub));
                    grades.add(new Grade(sid, examList[e][0], SUBJECTS[sub], score, examList[e][1]));
                }
            }
        }

        // 문제 은행
        Question alg1 = addBankQuestion("Mathematics", "Algebra (Unit 2)", "Solve a quadratic equation by completing the square");
        Question alg2 = addBankQuestion("Mathematics", "Algebra (Unit 2)", "Factor a cubic polynomial");
        Question geo1 = addBankQuestion("Mathematics", "Geometry (Unit 4)", "Triangle area with two sides and the included angle");
        Question geo2 = addBankQuestion("Mathematics", "Geometry (Unit 4)", "Proof using congruent triangles (SAS)");
        Question geo3 = addBankQuestion("Mathematics", "Geometry (Unit 4)", "Find the radius from an inscribed angle");
        Question phy1 = addBankQuestion("Science", "Physics (Unit 3)", "Calculate acceleration from a velocity-time graph");
        addBankQuestion("Science", "Physics (Unit 3)", "Apply Newton's second law on an incline");
        Question chem1 = addBankQuestion("Science", "Chemistry (Unit 2)", "Balance a combustion reaction");
        addBankQuestion("Science", "Chemistry (Unit 2)", "Calculate the molar mass of a compound");
        Question gram1 = addBankQuestion("English", "Grammar (Unit 1)", "Choose the correct perfect tense form");
        addBankQuestion("English", "Grammar (Unit 1)", "Fix subject-verb agreement errors");
        Question read1 = addBankQuestion("English", "Reading (Unit 4)", "Infer the author's intention");
        addBankQuestion("English", "Reading (Unit 4)", "Identify the main idea of a paragraph");
        Question his1 = addBankQuestion("History", "Modern Era (Unit 5)", "Order the causes of the industrial revolution");
        Question his2 = addBankQuestion("History", "Modern Era (Unit 5)", "Match treaties with their years");
        addBankQuestion("History", "Modern Era (Unit 5)", "Explain the effects of the printing press");

        // Emma 오답 (수학 Geometry 가 가장 취약하도록)
        String emmaId = students.get(0).getStudentId();
        addWrongAnswer(emmaId, geo1.getQuestionId(), "2025-04-23");
        addWrongAnswer(emmaId, geo2.getQuestionId(), "2025-04-10");
        addWrongAnswer(emmaId, geo3.getQuestionId(), "2025-03-12").setResolved(true);
        addWrongAnswer(emmaId, alg1.getQuestionId(), "2024-12-10").setResolved(true);
        addWrongAnswer(emmaId, phy1.getQuestionId(), "2025-04-20");
        addWrongAnswer(emmaId, gram1.getQuestionId(), "2025-04-18");
        addWrongAnswer(emmaId, his1.getQuestionId(), "2025-04-15");
        addWrongAnswer(emmaId, his2.getQuestionId(), "2025-03-28").setResolved(true);

        // 다른 학생 오답 몇 건
        String liamId = students.get(1).getStudentId();
        addWrongAnswer(liamId, chem1.getQuestionId(), "2025-04-20");
        addWrongAnswer(liamId, read1.getQuestionId(), "2025-04-18");
        addWrongAnswer(students.get(2).getStudentId(), alg2.getQuestionId(), "2025-04-23");
    }
}