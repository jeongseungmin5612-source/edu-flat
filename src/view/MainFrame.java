package view;

import controller.AnalysisManager;
import controller.Database;
import controller.GradeManager;
import controller.StudentManager;
import model.Chart;
import model.Goal;
import model.Grade;
import model.Question;
import model.Report;
import model.Statistics;
import model.Student;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 에듀 플랫(Edu Flat)의 메인 사용자 인터페이스 화면
 */
public class MainFrame extends JFrame {

    private static final String[] SUBJECTS = Database.SUBJECTS;
    private static final String[] ATTENDANCE = {"Present", "Absent"};
    private static final String STATUS_ALL = "All";
    private static final String STATUS_OPEN = "Unresolved";
    private static final String STATUS_DONE = "Resolved";
    private static final String UP = "\u25B2";
    private static final String DOWN = "\u25BC";

    private static final Color[] AVATAR_COLORS = {
            new Color(63, 81, 181), new Color(0, 150, 136), new Color(233, 30, 99),
            new Color(255, 152, 0), new Color(121, 85, 72), new Color(0, 121, 193)
    };

    // 컨트롤러
    private final StudentManager studentManager = new StudentManager();
    private final GradeManager gradeManager = new GradeManager();
    private final AnalysisManager analysisManager = new AnalysisManager();

    // 상태
    private Student currentStudent;
    private boolean refreshingList = false;
    private boolean updatingExam = false;
    private Report lastReport = null; // '취약점 분석 실행' 결과 (실행 전에는 null)

    // 공통
    private JLabel statusLabel;
    private JLabel studentCountLabel;
    private Avatar summaryAvatar;
    private JLabel summaryName, summaryDetail;

    // 좌측 학생 목록
    private DefaultListModel<Student> listModel;
    private JList<Student> studentList;
    private JTextField searchField;

    // Profile
    private JLabel lblAvg, lblRank, lblWeak, lblUnresolved;
    private JTextField tfStudentId, tfName, tfPersonalInfo;
    private JComboBox<String> cbAttendance;
    private JCheckBox chkAssignment;

    // Grade Input
    private JTextField tfExamName, tfExamDate;
    private JComboBox<String> cbExam;
    private DefaultTableModel scoreModel;
    private JTable scoreTable;
    private DefaultTableModel statsModel;

    // Grade Trends
    private JComboBox<String> cbTrendSubject;
    private ChartPanel trendChartPanel;
    private DefaultTableModel gradeTableModel;

    // Wrong Answers
    private JComboBox<String> cbWaStatus, cbWaSubject;
    private DefaultTableModel waModel;
    private JTable waTable;
    private JLabel waSummaryLabel;
    private final List<Question> visibleWrong = new ArrayList<>();

    // Analysis
    private JLabel lblRepSubject, lblRepType, lblRepAdvice;
    private ChartPanel wrongChartPanel;
    private JLabel lblGoal, eventLabel;
    private JButton btnSetGoal, btnUpdateProgress;
    private JSpinner spCompleted;
    private JProgressBar progressBar;

    public MainFrame() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Student Grade Management System - Edu Flat");
        setSize(1200, 880);
        setMinimumSize(new Dimension(1000, 740));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildStudentPanel(), buildTabs());
        split.setDividerLocation(300);
        split.setDividerSize(4);
        split.setBorder(null);
        split.setContinuousLayout(true);
        split.setBackground(Theme.BG);
        root.add(split, BorderLayout.CENTER);

        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
        refreshStudentList();
    }

    // =========================================================
    // 메뉴바 / 헤더 / 상태바
    // =========================================================
    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Edu Flat\nStudent Grade Management System", "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(help);
        return bar;
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY_DARK, getWidth(), 0, Theme.PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel titleBox = Theme.panel(new GridLayout(2, 1, 0, 2));
        JLabel title = new JLabel("Edu Flat");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Student Grade Management System");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(new Color(215, 220, 245));
        titleBox.add(title);
        titleBox.add(sub);
        header.add(titleBox, BorderLayout.WEST);

        JLabel role = new JLabel("Teacher Dashboard", SwingConstants.RIGHT);
        role.setFont(Theme.FONT_BOLD);
        role.setForeground(Color.WHITE);
        header.add(role, BorderLayout.EAST);
        return header;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(6, 16, 6, 16)));
        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_SUB);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void updateStatusBar() {
        statusLabel.setText("Total Students: " + studentManager.getStudents().size()
                + "   |   Selected: " + (currentStudent == null ? "-" : currentStudent.getName()));
    }

    // =========================================================
    // 좌측 학생 목록
    // =========================================================
    private JComponent buildStudentPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG);
        wrapper.setBorder(new EmptyBorder(16, 16, 16, 8));

        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 12));

        JPanel top = Theme.panel(new BorderLayout(0, 10));
        studentCountLabel = Theme.sectionTitle("Students");
        searchField = createSearchField();
        top.add(studentCountLabel, BorderLayout.NORTH);
        top.add(searchField, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        studentList = new JList<>(listModel);
        studentList.setCellRenderer(new StudentCell());
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentList.setFixedCellHeight(56);
        studentList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || refreshingList) return;
            Student s = studentList.getSelectedValue();
            if (s != null) loadStudent(s);
        });
        card.add(Theme.scroll(studentList), BorderLayout.CENTER);

        JPanel btns = Theme.panel(new GridLayout(1, 2, 10, 0));
        JButton btnAdd = Theme.button("+ Add", Theme.PRIMARY);
        JButton btnDel = Theme.button("Delete", Theme.DANGER);
        btnAdd.addActionListener(e -> onAddStudent());
        btnDel.addActionListener(e -> onDeleteStudent());
        btns.add(btnAdd);
        btns.add(btnDel);
        card.add(btns, BorderLayout.SOUTH);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JTextField createSearchField() {
        final JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(160, 166, 175));
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("Search by name or ID...", in.left,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
        Theme.style(tf);
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { tf.repaint(); }

            @Override
            public void focusLost(FocusEvent e) { tf.repaint(); }
        });
        tf.getDocument().addDocumentListener(new DocAdapter(this::refreshStudentList));
        return tf;
    }

    private void onAddStudent() {
        String name = JOptionPane.showInputDialog(this, "Enter new student name:", "Add Student", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        if (!studentManager.addStudent(name)) {
            warn("학생 이름을 입력해주세요.");
            return;
        }
        List<Student> all = studentManager.getStudents();
        Student added = all.get(all.size() - 1);
        searchField.setText("");
        refreshStudentList();
        studentList.setSelectedValue(added, true); // 선택 이벤트로 모든 탭이 갱신됨
        loadScoreTable();
    }

    private void onDeleteStudent() {
        Student s = studentList.getSelectedValue();
        if (s == null) {
            warn("삭제할 학생을 목록에서 먼저 선택해주세요.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "'" + s.getName() + "' 학생을 정말 삭제하시겠습니까?\n(성적/오답/목표 기록도 함께 삭제됩니다)",
                "Delete Student", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            studentManager.removeStudent(s.getStudentId());
            currentStudent = null;
            refreshStudentList();
            loadScoreTable();
        }
    }

    // =========================================================
    // 우측: 학생 요약 + 탭
    // =========================================================
    private JComponent buildTabs() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBackground(Theme.BG);
        wrapper.setBorder(new EmptyBorder(16, 8, 16, 16));

        wrapper.add(buildSummaryCard(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("  Profile  ", buildProfileTab());
        tabs.addTab("  Grade Input  ", buildGradeInputTab());
        tabs.addTab("  Grade Trends  ", buildTrendsTab());
        tabs.addTab("  Wrong Answers  ", buildWrongAnswerTab());
        tabs.addTab("  Analysis  ", buildAnalysisTab());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildSummaryCard() {
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(12, 18, 12, 18));

        summaryAvatar = new Avatar(52);
        summaryName = new JLabel(" ");
        summaryName.setFont(new Font("SansSerif", Font.BOLD, 18));
        summaryName.setForeground(Theme.TEXT);
        summaryDetail = new JLabel(" ");
        summaryDetail.setFont(Theme.FONT);
        summaryDetail.setForeground(Theme.TEXT_SUB);

        JPanel text = Theme.panel(new GridLayout(2, 1, 0, 2));
        text.add(summaryName);
        text.add(summaryDetail);

        card.add(summaryAvatar, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    // ---------------------------------------------------------
    // Profile (UC1: 학생 통합 정보 관리)
    // ---------------------------------------------------------
    private JComponent buildProfileTab() {
        JPanel page = Theme.page(new BorderLayout(0, 16));

        lblAvg = new JLabel("-");
        lblRank = new JLabel("-");
        lblWeak = new JLabel("-");
        lblUnresolved = new JLabel("-");
        JPanel stats = Theme.panel(new GridLayout(1, 4, 16, 0));
        stats.add(Theme.statCard("Average Score", lblAvg, Theme.PRIMARY));
        stats.add(Theme.statCard("Latest Exam Rank", lblRank, Theme.SUCCESS));
        stats.add(Theme.statCard("Weakest Subject", lblWeak, Theme.WARNING));
        stats.add(Theme.statCard("Unresolved Wrong Answers", lblUnresolved, Theme.DANGER));
        page.add(stats, BorderLayout.NORTH);

        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 16));
        card.add(Theme.sectionTitle("Student Profile"), BorderLayout.NORTH);

        tfStudentId = new JTextField();
        tfStudentId.setEditable(false);
        tfName = new JTextField();
        tfName.setEditable(false);
        tfPersonalInfo = new JTextField();
        cbAttendance = new JComboBox<>(ATTENDANCE);
        chkAssignment = new JCheckBox("Submitted");

        JPanel fields = Theme.panel(new GridBagLayout());
        addRow(fields, 0, "Student ID", tfStudentId);
        addRow(fields, 1, "Name", tfName);
        addRow(fields, 2, "Personal Info", tfPersonalInfo);
        addRow(fields, 3, "Attendance", cbAttendance);
        addRow(fields, 4, "Assignment", chkAssignment);

        JPanel center = Theme.panel(new BorderLayout());
        center.add(fields, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);

        JPanel btnRow = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton btnUpdate = Theme.button("Save Profile", Theme.PRIMARY);
        btnUpdate.addActionListener(e -> onUpdateProfile());
        btnRow.add(btnUpdate);
        card.add(btnRow, BorderLayout.SOUTH);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private void onUpdateProfile() {
        if (currentStudent == null) {
            warn("먼저 학생을 선택해주세요.");
            return;
        }
        Object personalInfo = tfPersonalInfo.getText();
        boolean present = "Present".equals(cbAttendance.getSelectedItem());
        boolean ok = studentManager.updateStudentProfile(
                currentStudent.getStudentId(), personalInfo, present, chkAssignment.isSelected());
        if (!ok) {
            warn("필수 정보(인적사항)가 누락되었습니다. 인적사항을 입력해주세요.");
            return;
        }
        refreshProfile(); // 통합된 최신 프로필 화면 표시
        JOptionPane.showMessageDialog(this, "Profile updated successfully.", "Save Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------------------------------------------------
    // Grade Input (UC2: 성적 입력 및 자동 통계)
    // ---------------------------------------------------------
    private JComponent buildGradeInputTab() {
        JPanel page = Theme.page(new BorderLayout(0, 12));

        // 1. 시험 생성
        Theme.CardPanel examCard = new Theme.CardPanel(new BorderLayout(0, 8));
        examCard.add(Theme.sectionTitle("1. Create Exam"), BorderLayout.NORTH);
        tfExamName = new JTextField();
        tfExamDate = new JTextField(LocalDate.now().toString());
        Theme.style(tfExamName);
        Theme.style(tfExamDate);
        tfExamName.setPreferredSize(new Dimension(220, 36));
        tfExamDate.setPreferredSize(new Dimension(130, 36));
        JButton btnCreate = Theme.button("Create Exam", Theme.PRIMARY);
        btnCreate.addActionListener(e -> onCreateExam());
        JPanel examRow = Theme.panel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        examRow.add(smallLabel("Exam name"));
        examRow.add(tfExamName);
        examRow.add(smallLabel("Date (yyyy-MM-dd)"));
        examRow.add(tfExamDate);
        examRow.add(btnCreate);
        examCard.add(examRow, BorderLayout.CENTER);
        page.add(examCard, BorderLayout.NORTH);

        // 2. 점수 입력 표 (학생 x 과목)
        Theme.CardPanel scoreCard = new Theme.CardPanel(new BorderLayout(0, 8));
        JPanel head = Theme.panel(new BorderLayout());
        head.add(Theme.sectionTitle("2. Enter Scores (0 - 100)"), BorderLayout.WEST);

        cbExam = new JComboBox<>();
        cbExam.setFont(Theme.FONT);
        cbExam.addActionListener(e -> {
            if (!updatingExam) loadScoreTable();
        });
        JButton btnReset = Theme.button("Reset", Theme.SECONDARY);
        JButton btnSave = Theme.button("Save Grades", Theme.PRIMARY);
        btnReset.addActionListener(e -> loadScoreTable());
        btnSave.addActionListener(e -> onSaveGrades());
        JPanel headRight = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headRight.add(smallLabel("Exam"));
        headRight.add(cbExam);
        headRight.add(btnReset);
        headRight.add(btnSave);
        head.add(headRight, BorderLayout.EAST);
        scoreCard.add(head, BorderLayout.NORTH);

        String[] cols = new String[2 + SUBJECTS.length];
        cols[0] = "ID";
        cols[1] = "Name";
        System.arraycopy(SUBJECTS, 0, cols, 2, SUBJECTS.length);
        scoreModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column >= 2; }
        };
        scoreTable = new JTable(scoreModel);
        Theme.styleTable(scoreTable);
        scoreTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        scoreTable.setSurrendersFocusOnKeystroke(true);
        for (int i = 2; i < cols.length; i++) {
            scoreTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer());
        }
        scoreTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        scoreTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        scoreCard.add(Theme.scroll(scoreTable), BorderLayout.CENTER);

        // 3. 통계 표
        Theme.CardPanel statCard = new Theme.CardPanel(new BorderLayout(0, 8));
        statCard.add(Theme.sectionTitle("3. Statistics (Total / Average / Rank)"), BorderLayout.NORTH);
        statsModel = new DefaultTableModel(new String[]{"Rank", "Student", "Total", "Average"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable statsTable = new JTable(statsModel);
        Theme.styleTable(statsTable);
        statsTable.setDefaultRenderer(Object.class, centerRenderer());
        statsTable.setDefaultRenderer(Number.class, centerRenderer());
        statCard.add(Theme.scroll(statsTable), BorderLayout.CENTER);

        JPanel center = Theme.panel(new GridLayout(2, 1, 0, 12));
        center.add(scoreCard);
        center.add(statCard);
        page.add(center, BorderLayout.CENTER);

        reloadExamCombo(null);
        return page;
    }

    private void reloadExamCombo(String select) {
        updatingExam = true;
        cbExam.removeAllItems();
        for (String id : gradeManager.getExamIds()) cbExam.addItem(id);
        if (select != null) cbExam.setSelectedItem(select);
        else if (cbExam.getItemCount() > 0) cbExam.setSelectedIndex(cbExam.getItemCount() - 1);
        updatingExam = false;
        loadScoreTable();
    }

    private void onCreateExam() {
        String name = tfExamName.getText().trim();
        String date = tfExamDate.getText().trim();
        if (name.isEmpty()) {
            warn("시험 이름을 입력해주세요.");
            return;
        }
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            warn("날짜 형식이 올바르지 않습니다. (예: 2025-04-23)");
            return;
        }
        String id = gradeManager.createExam(name, date);
        if (id == null) {
            warn("이미 존재하는 시험 이름입니다.");
            return;
        }
        tfExamName.setText("");
        reloadExamCombo(id);
        JOptionPane.showMessageDialog(this, "Exam created. Enter the scores and press 'Save Grades'.",
                "Create Exam", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 선택된 시험의 저장된 점수와 통계를 표에 불러온다 */
    private void loadScoreTable() {
        if (scoreTable.isEditing()) scoreTable.getCellEditor().cancelCellEditing();
        scoreModel.setRowCount(0);
        String examId = (String) cbExam.getSelectedItem();

        Map<String, Statistics> stats = new LinkedHashMap<>();
        for (Student s : studentManager.getStudents()) {
            Object[] row = new Object[2 + SUBJECTS.length];
            row[0] = s.getStudentId();
            row[1] = s.getName();
            for (int i = 0; i < SUBJECTS.length; i++) row[2 + i] = "";
            if (examId != null) {
                List<Grade> saved = gradeManager.getExamGrades(examId, s.getStudentId());
                for (Grade g : saved) {
                    for (int i = 0; i < SUBJECTS.length; i++) {
                        if (SUBJECTS[i].equals(g.getSubject())) row[2 + i] = String.valueOf(g.getScore());
                    }
                }
                if (!saved.isEmpty()) stats.put(s.getStudentId(), gradeManager.getStatistics(examId, s.getStudentId()));
            }
            scoreModel.addRow(row);
        }
        showStats(stats);
    }

    private void onSaveGrades() {
        String examId = (String) cbExam.getSelectedItem();
        if (examId == null) {
            warn("먼저 시험을 생성해주세요.");
            return;
        }
        if (scoreTable.isEditing()) scoreTable.getCellEditor().stopCellEditing();

        Map<String, List<Grade>> scores = new LinkedHashMap<>();
        for (int r = 0; r < scoreModel.getRowCount(); r++) {
            String sid = String.valueOf(scoreModel.getValueAt(r, 0));
            String name = String.valueOf(scoreModel.getValueAt(r, 1));
            List<Grade> list = new ArrayList<>();
            for (int c = 0; c < SUBJECTS.length; c++) {
                Object v = scoreModel.getValueAt(r, 2 + c);
                String text = (v == null) ? "" : v.toString().trim();
                if (text.isEmpty()) continue; // 비어 있으면 해당 과목은 응시하지 않은 것으로 처리

                int score;
                try {
                    score = Integer.parseInt(text);
                } catch (NumberFormatException ex) {
                    warnInvalidScore(name, SUBJECTS[c], text);
                    return;
                }
                if (!GradeManager.isValidScore(score)) { // 유효하지 않은 점수는 저장 차단
                    warnInvalidScore(name, SUBJECTS[c], text);
                    return;
                }
                list.add(new Grade(SUBJECTS[c], score));
            }
            scores.put(sid, list);
        }

        Map<String, Statistics> result = gradeManager.saveGrades(examId, scores);
        if (result == null) {
            warn("저장에 실패했습니다.");
            return;
        }
        showStats(result);
        refreshTrends();
        refreshStats();
        JOptionPane.showMessageDialog(this, "Grades saved. Total / Average / Rank have been calculated.",
                "Save Grades", JOptionPane.INFORMATION_MESSAGE);
    }

    private void warnInvalidScore(String student, String subject, String text) {
        warn(student + " / " + subject + ": '" + text + "' 은(는) 올바른 점수가 아닙니다.\n0~100 사이의 정수를 입력해주세요.");
    }

    /** 통계 표 갱신 (등수 순) */
    private void showStats(Map<String, Statistics> stats) {
        List<Map.Entry<String, Statistics>> entries = new ArrayList<>(stats.entrySet());
        entries.sort((a, b) -> Integer.compare(a.getValue().getRank(), b.getValue().getRank()));
        statsModel.setRowCount(0);
        for (Map.Entry<String, Statistics> e : entries) {
            Student s = studentManager.findStudent(e.getKey());
            Statistics st = e.getValue();
            statsModel.addRow(new Object[]{
                    st.getRank(),
                    s == null ? e.getKey() : s.getName(),
                    st.getTotalScore(),
                    String.format("%.1f", st.getAverage())
            });
        }
    }

    // ---------------------------------------------------------
    // Grade Trends (UC3: 성적 데이터 시각화)
    // 위: 그래프 (남는 공간을 모두 사용) / 아래: 시험별 요약표 (고정 높이)
    // ---------------------------------------------------------
    private JComponent buildTrendsTab() {
        JPanel page = Theme.page(new BorderLayout(0, 12));

        // 그래프 카드
        Theme.CardPanel chartCard = new Theme.CardPanel(new BorderLayout(0, 8));
        JPanel bar = Theme.panel(new BorderLayout());
        bar.add(Theme.sectionTitle("Grade Trends"), BorderLayout.WEST);

        JPanel filter = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cbTrendSubject = new JComboBox<>(withAllSubjects());
        cbTrendSubject.setFont(Theme.FONT);
        cbTrendSubject.addActionListener(e -> refreshTrends());
        filter.add(smallLabel("Subject"));
        filter.add(cbTrendSubject);
        bar.add(filter, BorderLayout.EAST);
        chartCard.add(bar, BorderLayout.NORTH);

        trendChartPanel = createChartPanel(240);
        chartCard.add(trendChartPanel, BorderLayout.CENTER);
        page.add(chartCard, BorderLayout.CENTER);

        // 성적 기록표 카드: 시험 1회 = 1줄, 과목은 열
        Theme.CardPanel tableCard = new Theme.CardPanel(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(12, 18, 12, 18));
        tableCard.add(Theme.sectionTitle("Grade History  (latest first, change vs. previous exam)"), BorderLayout.NORTH);

        String[] cols = new String[3 + SUBJECTS.length];
        cols[0] = "Exam";
        cols[1] = "Date";
        System.arraycopy(SUBJECTS, 0, cols, 2, SUBJECTS.length);
        cols[cols.length - 1] = "Average";

        gradeTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(gradeTableModel);
        Theme.styleTable(table);
        table.setRowHeight(28);
        table.setDefaultRenderer(Object.class, new Theme.StripedRenderer() {
            @Override
            protected void decorate(Object value, boolean selected) {
                String s = String.valueOf(value);
                setHorizontalAlignment(CENTER);
                if (s.contains(UP)) {
                    setForeground(Theme.SUCCESS);
                    setFont(Theme.FONT_BOLD);
                } else if (s.contains(DOWN)) {
                    setForeground(Theme.DANGER);
                    setFont(Theme.FONT_BOLD);
                } else {
                    setForeground(Theme.TEXT);
                    setFont(Theme.FONT);
                }
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);

        JScrollPane sp = Theme.scroll(table);
        sp.setPreferredSize(new Dimension(0, 175)); // 헤더 + 약 5줄
        tableCard.add(sp, BorderLayout.CENTER);
        page.add(tableCard, BorderLayout.SOUTH);
        return page;
    }

    // ---------------------------------------------------------
    // Wrong Answers (UC4: 오답 데이터 입력)
    // ---------------------------------------------------------
    private JComponent buildWrongAnswerTab() {
        JPanel page = Theme.page(new BorderLayout());
        Theme.CardPanel card = new Theme.CardPanel(new BorderLayout(0, 12));

        JPanel top = Theme.panel(new BorderLayout(0, 10));
        top.add(Theme.sectionTitle("Wrong Answer Notes"), BorderLayout.NORTH);

        cbWaStatus = new JComboBox<>(new String[]{STATUS_ALL, STATUS_OPEN, STATUS_DONE});
        cbWaSubject = new JComboBox<>(withAllSubjects());
        cbWaStatus.setFont(Theme.FONT);
        cbWaSubject.setFont(Theme.FONT);
        cbWaStatus.addActionListener(e -> refreshWrongAnswers());
        cbWaSubject.addActionListener(e -> refreshWrongAnswers());

        JPanel filters = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(smallLabel("Status"));
        filters.add(cbWaStatus);
        filters.add(smallLabel("Subject"));
        filters.add(cbWaSubject);

        waSummaryLabel = new JLabel("", SwingConstants.RIGHT);
        waSummaryLabel.setFont(Theme.FONT_BOLD);
        waSummaryLabel.setForeground(Theme.TEXT_SUB);

        JPanel filterRow = Theme.panel(new BorderLayout());
        filterRow.add(filters, BorderLayout.WEST);
        filterRow.add(waSummaryLabel, BorderLayout.EAST);
        top.add(filterRow, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        waModel = new DefaultTableModel(new String[]{"Date", "ID", "Subject", "Unit", "Question", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        waTable = new JTable(waModel);
        Theme.styleTable(waTable);
        waTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {90, 60, 100, 150, 300, 90};
        for (int i = 0; i < widths.length; i++) {
            waTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        waTable.getColumnModel().getColumn(5).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            protected void decorate(Object value, boolean selected) {
                setHorizontalAlignment(CENTER);
                setFont(Theme.FONT_BOLD);
                setForeground(STATUS_DONE.equals(String.valueOf(value)) ? Theme.SUCCESS : Theme.DANGER);
            }
        });
        waTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onToggleResolved();
            }
        });
        card.add(Theme.scroll(waTable), BorderLayout.CENTER);

        JPanel btnRow = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnBank = Theme.button("+ Bank Question", Theme.SECONDARY);
        JButton btnAdd = Theme.button("+ Add Wrong", Theme.PRIMARY);
        JButton btnToggle = Theme.button("Toggle Resolved", Theme.SUCCESS);
        JButton btnDelete = Theme.button("Delete", Theme.DANGER);
        btnBank.addActionListener(e -> onAddBankQuestion());
        btnAdd.addActionListener(e -> onAddWrongAnswer());
        btnToggle.addActionListener(e -> onToggleResolved());
        btnDelete.addActionListener(e -> onDeleteWrongAnswer());
        btnRow.add(btnBank);
        btnRow.add(btnAdd);
        btnRow.add(btnToggle);
        btnRow.add(btnDelete);
        card.add(btnRow, BorderLayout.SOUTH);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    /** 문제 은행에 새 문제 등록 */
    private void onAddBankQuestion() {
        JComboBox<String> subject = new JComboBox<>(SUBJECTS);
        JTextField unit = new JTextField();
        JTextField content = new JTextField();

        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "Subject", subject);
        addRow(p, 1, "Unit", unit);
        addRow(p, 2, "Question", content);
        content.setPreferredSize(new Dimension(360, 36));

        int res = JOptionPane.showConfirmDialog(this, p, "Add Question to Bank",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        Question q = analysisManager.addBankQuestion((String) subject.getSelectedItem(), unit.getText(), content.getText());
        if (q == null) {
            warn("단원과 문제 내용을 입력해주세요.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Added to the question bank as " + q.getQuestionId() + ".",
                "Question Bank", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 문제 은행에서 문제를 골라 학생의 오답으로 등록 */
    private void onAddWrongAnswer() {
        if (currentStudent == null) {
            warn("먼저 학생을 선택해주세요.");
            return;
        }
        final JComboBox<String> subjectBox = new JComboBox<>(SUBJECTS);
        final JComboBox<Question> qBox = new JComboBox<>();
        JTextField date = new JTextField(LocalDate.now().toString());

        Runnable reload = () -> {
            qBox.removeAllItems();
            for (Question q : analysisManager.getQuestionBank((String) subjectBox.getSelectedItem())) qBox.addItem(q);
        };
        subjectBox.addActionListener(e -> reload.run());
        reload.run();

        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "Subject", subjectBox);
        addRow(p, 1, "Question", qBox);
        addRow(p, 2, "Date", date);
        qBox.setPreferredSize(new Dimension(520, 36));

        int res = JOptionPane.showConfirmDialog(this, p, "Add Wrong Answer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        Question selected = (Question) qBox.getSelectedItem();
        if (selected == null) {
            warn("선택한 과목의 문제 은행이 비어 있습니다. '+ Bank Question'으로 먼저 문제를 등록해주세요.");
            return;
        }
        try {
            LocalDate.parse(date.getText().trim());
        } catch (DateTimeParseException ex) {
            warn("날짜 형식이 올바르지 않습니다. (예: 2025-04-23)");
            return;
        }
        Question added = analysisManager.addWrongAnswer(currentStudent.getStudentId(),
                selected.getQuestionId(), date.getText().trim());
        if (added == null) {
            warn("이미 이 학생의 오답으로 등록된 문제입니다.");
            return;
        }
        refreshWrongRelated();
    }

    private void onToggleResolved() {
        int row = waTable.getSelectedRow();
        if (row < 0 || row >= visibleWrong.size()) {
            warn("먼저 목록에서 문제를 선택해주세요.");
            return;
        }
        Question q = visibleWrong.get(row);
        analysisManager.setResolved(q, !q.isResolved());
        refreshWrongRelated();
        if (row < waTable.getRowCount()) waTable.setRowSelectionInterval(row, row);
    }

    private void onDeleteWrongAnswer() {
        int row = waTable.getSelectedRow();
        if (row < 0 || row >= visibleWrong.size()) {
            warn("삭제할 문제를 먼저 선택해주세요.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "선택한 오답을 삭제하시겠습니까?", "Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            analysisManager.removeWrongAnswer(visibleWrong.get(row));
            refreshWrongRelated();
        }
    }

    // ---------------------------------------------------------
    // Analysis (UC4: 취약점 분석 / UC5: 학습 목표 관리)
    // 왼쪽: 리포트 + 목표 / 오른쪽: 단원별 오답 그래프 (전체 높이 사용)
    // ---------------------------------------------------------
    private JComponent buildAnalysisTab() {
        JPanel page = Theme.page(new GridLayout(1, 2, 12, 0));

        // ===== 왼쪽 열 =====
        JPanel left = Theme.panel(new BorderLayout(0, 12));

        // 취약점 리포트
        Theme.CardPanel report = new Theme.CardPanel(new BorderLayout(0, 10));
        report.add(Theme.sectionTitle("Vulnerability Analysis Report"), BorderLayout.NORTH);

        lblRepSubject = new JLabel();
        lblRepType = new JLabel();
        lblRepAdvice = new JLabel();
        for (JLabel l : new JLabel[]{lblRepSubject, lblRepType, lblRepAdvice}) {
            l.setFont(Theme.FONT);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        lblRepAdvice.setForeground(Theme.TEXT_SUB);

        JPanel rows = Theme.panel(null);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(lblRepSubject);
        rows.add(Box.createVerticalStrut(6));
        rows.add(lblRepType);
        rows.add(Box.createVerticalStrut(8));
        rows.add(lblRepAdvice);
        JPanel rowsWrap = Theme.panel(new BorderLayout());
        rowsWrap.add(rows, BorderLayout.NORTH);
        report.add(rowsWrap, BorderLayout.CENTER);

        JButton btnRun = Theme.button("Run Vulnerability Analysis", Theme.DANGER);
        btnRun.addActionListener(e -> onRunAnalysis());
        report.add(btnRun, BorderLayout.SOUTH);
        left.add(report, BorderLayout.NORTH);

        // 학습 목표 관리
        Theme.CardPanel goal = new Theme.CardPanel(new BorderLayout(0, 10));
        goal.add(Theme.sectionTitle("Data-Driven Goal Management"), BorderLayout.NORTH);

        lblGoal = new JLabel();
        lblGoal.setFont(Theme.FONT);
        lblGoal.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setFont(Theme.FONT_BOLD);
        progressBar.setForeground(Theme.SUCCESS);
        progressBar.setPreferredSize(new Dimension(0, 26));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        spCompleted = new JSpinner(new SpinnerNumberModel(0, 0, 1, 1));
        spCompleted.setFont(Theme.FONT);
        spCompleted.setPreferredSize(new Dimension(70, 32));
        btnUpdateProgress = Theme.button("Update Progress", Theme.SUCCESS);
        btnUpdateProgress.addActionListener(e -> onUpdateProgress());
        JPanel updateRow = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        updateRow.add(boldLabel("Completed"));
        updateRow.add(spCompleted);
        updateRow.add(btnUpdateProgress);
        updateRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        eventLabel = new JLabel(" ");
        eventLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        eventLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel body = Theme.panel(null);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(lblGoal);
        body.add(Box.createVerticalStrut(12));
        body.add(progressBar);
        body.add(Box.createVerticalStrut(10));
        body.add(updateRow);
        body.add(Box.createVerticalStrut(6));
        body.add(eventLabel);
        JPanel bodyWrap = Theme.panel(new BorderLayout());
        bodyWrap.add(body, BorderLayout.NORTH);
        goal.add(bodyWrap, BorderLayout.CENTER);

        btnSetGoal = Theme.button("Set Goal", Theme.PRIMARY);
        btnSetGoal.addActionListener(e -> onSetGoal());
        goal.add(btnSetGoal, BorderLayout.SOUTH);
        left.add(goal, BorderLayout.CENTER);

        // ===== 오른쪽 열: 단원별 오답 그래프 =====
        Theme.CardPanel chartCard = new Theme.CardPanel(new BorderLayout());
        chartCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        wrongChartPanel = createChartPanel(300);
        chartCard.add(wrongChartPanel, BorderLayout.CENTER);

        page.add(left);
        page.add(chartCard);
        return page;
    }

    /** '취약점 분석 실행' */
    private void onRunAnalysis() {
        if (currentStudent == null) {
            warn("먼저 학생을 선택해주세요.");
            return;
        }
        String id = currentId();
        lastReport = analysisManager.analyzeVulnerability(id, analysisManager.getWrongAnswers(id));
        renderReport(lastReport);
    }

    private void renderReport(Report r) {
        String hex = r.getUnresolved() == 0 ? "#43A047" : "#D32F2F"; // 취약점은 붉은색으로 강조
        lblRepSubject.setText("<html><body style='width:330px'><b>Vulnerable Subject: </b><font color='" + hex + "'><b>"
                + esc(r.getVulnerableSubject()) + "</b></font></body></html>");
        lblRepType.setText("<html><body style='width:330px'><b>Vulnerable Type: </b><font color='" + hex + "'><b>"
                + esc(r.getVulnerableType()) + "</b></font></body></html>");
        lblRepAdvice.setText(wrap(r.getRecommendation()));
        Chart chart = analysisManager.generateWrongAnswerChart(r);
        wrongChartPanel.setChart((JFreeChart) chart.getChartData());
    }

    /** 분석 결과를 지우고 '분석 실행' 안내 상태로 되돌림 */
    private void resetAnalysis() {
        lastReport = null;
        lblRepSubject.setText("<html><body style='width:330px'><b>Vulnerable Subject: </b>-</body></html>");
        lblRepType.setText("<html><body style='width:330px'><b>Vulnerable Type: </b>-</body></html>");
        lblRepAdvice.setText(wrap("Click 'Run Vulnerability Analysis' to analyze the wrong answers."));
        Chart chart = analysisManager.generateWrongAnswerChart(null);
        wrongChartPanel.setChart((JFreeChart) chart.getChartData());
    }

    /** '학습 목표 설정': 시스템이 목표를 추천하고 교사가 확정 */
    private void onSetGoal() {
        if (currentStudent == null) {
            warn("먼저 학생을 선택해주세요.");
            return;
        }
        if (lastReport == null) onRunAnalysis();
        Goal rec = analysisManager.recommendGoal(lastReport);

        JTextField name = new JTextField(rec.getGoalName());
        JSpinner target = new JSpinner(new SpinnerNumberModel(rec.getTargetTasks(), 1, 100, 1));
        JTextField due = new JTextField(rec.getDeadline());

        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "Goal", name);
        addRow(p, 1, "Target tasks", target);
        addRow(p, 2, "Deadline", due);
        name.setPreferredSize(new Dimension(380, 36));

        JLabel hint = new JLabel("Recommended from the vulnerability analysis. Edit it if needed, then confirm.");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.TEXT_SUB);

        int res = JOptionPane.showConfirmDialog(this, new Object[]{hint, p}, "Set Learning Goal",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            target.commitEdit();
        } catch (ParseException ignored) {
        }
        if (name.getText().trim().isEmpty()) {
            warn("목표 내용을 입력해주세요.");
            return;
        }
        try {
            LocalDate.parse(due.getText().trim());
        } catch (DateTimeParseException ex) {
            warn("기한 형식이 올바르지 않습니다. (예: 2025-05-31)");
            return;
        }
        int targetTasks = ((Number) target.getValue()).intValue();
        analysisManager.saveGoal(currentId(), new Goal(name.getText().trim(), targetTasks, due.getText().trim()));
        refreshGoal();
    }

    /** '진행 상황 업데이트' */
    private void onUpdateProgress() {
        Goal goal = analysisManager.getGoal(currentId());
        if (goal == null) {
            warn("먼저 학습 목표를 설정해주세요.");
            return;
        }
        try {
            spCompleted.commitEdit();
        } catch (ParseException ignored) {
        }
        goal.setCompletedTasks(((Number) spCompleted.getValue()).intValue());
        double p = analysisManager.updateGoalProgress(currentId(), goal, goal.getCompletedTasks());
        refreshGoal();
        if (p >= 100.0) {
            JOptionPane.showMessageDialog(this, "\uD83C\uDF89 Goal 100% Achieved! Congratulations!",
                    "Goal Achieved", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================
    // 데이터 로딩 / 갱신
    // =========================================================
    private void refreshStudentList() {
        String q = searchField.getText().trim().toLowerCase();
        String keepId = currentStudent == null ? null : currentStudent.getStudentId();

        refreshingList = true;
        listModel.clear();
        int selectIdx = -1;
        for (Student s : studentManager.getStudents()) {
            if (q.isEmpty() || s.getName().toLowerCase().contains(q) || s.getStudentId().toLowerCase().contains(q)) {
                listModel.addElement(s);
                if (s.getStudentId().equals(keepId)) selectIdx = listModel.size() - 1;
            }
        }
        if (selectIdx < 0 && !listModel.isEmpty()) selectIdx = 0;
        if (selectIdx >= 0) studentList.setSelectedIndex(selectIdx);
        refreshingList = false;

        studentCountLabel.setText("Students (" + listModel.size() + ")");

        Student selected = studentList.getSelectedValue();
        if (selected != currentStudent) loadStudent(selected);
        else updateStatusBar();
    }

    private void loadStudent(Student s) {
        currentStudent = s;
        refreshProfile();
        refreshTrends();
        refreshWrongAnswers();
        resetAnalysis();
        refreshGoal();
        updateStatusBar();
    }

    private String currentId() {
        return currentStudent == null ? "" : currentStudent.getStudentId();
    }

    private void refreshProfile() {
        if (currentStudent == null) {
            tfStudentId.setText("");
            tfName.setText("");
            tfPersonalInfo.setText("");
            summaryName.setText("No student selected");
            summaryDetail.setText(" ");
            summaryAvatar.set("?", Theme.SECONDARY);
        } else {
            Student s = currentStudent;
            tfStudentId.setText(s.getStudentId());
            tfName.setText(s.getName());
            tfPersonalInfo.setText(s.getPersonalInfo());
            cbAttendance.setSelectedItem(s.isPresent() ? "Present" : "Absent");
            chkAssignment.setSelected(s.isAssignmentSubmitted());

            summaryName.setText(s.getName());
            summaryDetail.setText("ID: " + s.getStudentId()
                    + "   |   Attendance: " + (s.isPresent() ? "Present" : "Absent")
                    + "   |   Assignment: " + (s.isAssignmentSubmitted() ? "Submitted" : "Not submitted")
                    + "   |   " + s.getPersonalInfo());
            summaryAvatar.set(initialOf(s.getName()), avatarColor(s.getName()));
        }
        refreshStats();
    }

    private void refreshStats() {
        String id = currentId();
        List<Grade> grades = gradeManager.getGradeHistory(id);
        if (grades.isEmpty()) {
            lblAvg.setText("-");
            lblRank.setText("-");
            lblWeak.setText("-");
            lblRank.setToolTipText(null);
            lblWeak.setToolTipText(null);
        } else {
            double sum = 0;
            for (Grade g : grades) sum += g.getScore();
            lblAvg.setText(String.format("%.1f", sum / grades.size()));

            String latest = gradeManager.getLatestExamId(id);
            Statistics st = gradeManager.getStatistics(latest, id);
            lblRank.setText("#" + st.getRank() + " / " + gradeManager.getParticipantCount(latest));
            lblRank.setToolTipText("Latest exam: " + latest);

            Map<String, Double> avgs = gradeManager.calculateSubjectAverages(id);
            String weak = null;
            for (Map.Entry<String, Double> e : avgs.entrySet()) {
                if (weak == null || e.getValue() < avgs.get(weak)) weak = e.getKey();
            }
            lblWeak.setText(weak);
            lblWeak.setToolTipText(String.format("Average %.1f", avgs.get(weak)));
        }
        int open = 0;
        for (Question q : analysisManager.getWrongAnswers(id)) if (!q.isResolved()) open++;
        lblUnresolved.setText(String.valueOf(open));
    }

    /** 그래프 + 시험별 요약표 갱신 */
    private void refreshTrends() {
        String id = currentId();
        String subject = (String) cbTrendSubject.getSelectedItem();

        // 그래프 (과목 필터 적용)
        Chart chart = gradeManager.generateGradeTrendChart(id, subject);
        trendChartPanel.setChart((JFreeChart) chart.getChartData());

        // 표: 시험 1회 = 1줄, 각 칸 = "점수  ▲증감"
        gradeTableModel.setRowCount(0);
        Map<String, Integer> last = new HashMap<>(); // 과목별 직전 시험 점수
        List<Object[]> rows = new ArrayList<>();
        for (String examId : gradeManager.getExamIds()) { // 날짜 오름차순
            List<Grade> list = gradeManager.getExamGrades(examId, id);
            if (list.isEmpty()) continue;

            Object[] row = new Object[3 + SUBJECTS.length];
            row[0] = examId;
            row[1] = gradeManager.getExamDate(examId);
            for (int i = 0; i < SUBJECTS.length; i++) row[2 + i] = "-";

            double sum = 0;
            for (Grade g : list) {
                for (int i = 0; i < SUBJECTS.length; i++) {
                    if (!SUBJECTS[i].equals(g.getSubject())) continue;
                    Integer prev = last.get(g.getSubject());
                    String cell = String.valueOf(g.getScore());
                    if (prev != null) {
                        if (g.getScore() > prev) cell += "  " + UP + " " + (g.getScore() - prev);
                        else if (g.getScore() < prev) cell += "  " + DOWN + " " + (prev - g.getScore());
                    }
                    row[2 + i] = cell;
                }
                sum += g.getScore();
            }
            for (Grade g : list) last.put(g.getSubject(), g.getScore());

            row[row.length - 1] = String.format("%.1f", sum / list.size());
            rows.add(row);
        }
        Collections.reverse(rows); // 최신 시험이 위로
        for (Object[] row : rows) gradeTableModel.addRow(row);
    }

    private void refreshWrongAnswers() {
        String status = (String) cbWaStatus.getSelectedItem();
        String subject = (String) cbWaSubject.getSelectedItem();

        visibleWrong.clear();
        waModel.setRowCount(0);

        List<Question> all = analysisManager.getWrongAnswers(currentId());
        int open = 0;
        for (Question q : all) {
            if (!q.isResolved()) open++;
            if (STATUS_OPEN.equals(status) && q.isResolved()) continue;
            if (STATUS_DONE.equals(status) && !q.isResolved()) continue;
            if (!GradeManager.ALL_SUBJECTS.equals(subject) && !q.getSubject().equals(subject)) continue;
            visibleWrong.add(q);
            waModel.addRow(new Object[]{q.getWrongDate(), q.getQuestionId(), q.getSubject(), q.getUnit(),
                    q.getContent(), q.isResolved() ? STATUS_DONE : STATUS_OPEN});
        }
        waSummaryLabel.setText(String.format("Total %d   |   Unresolved %d   |   Resolved %d",
                all.size(), open, all.size() - open));
    }

    private void refreshGoal() {
        Goal goal = analysisManager.getGoal(currentId());
        btnSetGoal.setEnabled(currentStudent != null);

        if (goal == null) {
            lblGoal.setText(wrap("No goal set yet. Click 'Set Goal' to get a recommendation."));
            progressBar.setValue(0);
            progressBar.setString("-");
            spCompleted.setEnabled(false);
            btnUpdateProgress.setEnabled(false);
            eventLabel.setText(" ");
            return;
        }

        int target = goal.getTargetTasks();
        int done = Math.min(goal.getCompletedTasks(), target);
        spCompleted.setModel(new SpinnerNumberModel(done, 0, target, 1));
        spCompleted.setEnabled(true);
        btnUpdateProgress.setEnabled(true);

        lblGoal.setText("<html><body style='width:330px'><b>Goal:</b> " + esc(goal.getGoalName())
                + "<br><span style='color:#6C757D'>Target " + target + " tasks  |  Due "
                + esc(goal.getDeadline()) + "</span></body></html>");

        double p = analysisManager.updateGoalProgress(currentId(), goal, done);
        progressBar.setValue((int) Math.round(p));
        progressBar.setString(String.format("%d / %d  (%.0f%%)", done, target, p));
        if (p >= 100.0) {
            eventLabel.setForeground(new Color(25, 118, 210));
            eventLabel.setText("\uD83C\uDF89 [EVENT] Goal 100% Achieved! Congratulations!");
        } else {
            eventLabel.setForeground(Theme.TEXT_SUB);
            eventLabel.setText((target - done) + " more to reach the goal.");
        }
    }

    /** 오답이 바뀌었을 때 함께 갱신해야 하는 화면들 */
    private void refreshWrongRelated() {
        refreshWrongAnswers();
        refreshStats();
        if (lastReport != null) onRunAnalysis(); // 이미 분석 결과가 떠 있으면 최신 데이터로 다시 분석
    }

    // =========================================================
    // 유틸리티
    // =========================================================
    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void addRow(JPanel p, int row, String label, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.weightx = 0;
        g.insets = new Insets(8, 0, 8, 16);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.TEXT_SUB);
        l.setPreferredSize(new Dimension(140, 30));
        p.add(l, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 8, 0);
        Theme.style(comp);
        p.add(comp, g);
    }

    private ChartPanel createChartPanel(int height) {
        ChartPanel cp = new ChartPanel(null);
        cp.setPreferredSize(new Dimension(400, height));
        cp.setBackground(Color.WHITE);
        cp.setDomainZoomable(false);
        cp.setRangeZoomable(false);
        cp.setMaximumDrawWidth(4000);
        cp.setMaximumDrawHeight(4000);
        return cp;
    }

    private static Theme.StripedRenderer centerRenderer() {
        return new Theme.StripedRenderer() {
            @Override
            protected void decorate(Object value, boolean selected) {
                setHorizontalAlignment(CENTER);
            }
        };
    }

    private static String[] withAllSubjects() {
        String[] a = new String[SUBJECTS.length + 1];
        a[0] = GradeManager.ALL_SUBJECTS;
        System.arraycopy(SUBJECTS, 0, a, 1, SUBJECTS.length);
        return a;
    }

    private static JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.TEXT_SUB);
        return l;
    }

    private static JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private static String initialOf(String name) {
        return (name == null || name.isEmpty()) ? "?" : name.substring(0, 1).toUpperCase();
    }

    private static Color avatarColor(String name) {
        return AVATAR_COLORS[Math.floorMod(name.hashCode(), AVATAR_COLORS.length)];
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** 긴 문장이 줄바꿈되도록 HTML 로 감싼다 (왼쪽 열 폭 기준) */
    private static String wrap(String s) {
        return "<html><body style='width:330px'>" + esc(s) + "</body></html>";
    }

    // =========================================================
    // 내부 클래스
    // =========================================================

    /** 문서 변경 시 Runnable 실행 */
    private static class DocAdapter implements DocumentListener {
        private final Runnable action;

        DocAdapter(Runnable action) { this.action = action; }

        @Override
        public void insertUpdate(DocumentEvent e) { action.run(); }

        @Override
        public void removeUpdate(DocumentEvent e) { action.run(); }

        @Override
        public void changedUpdate(DocumentEvent e) { action.run(); }
    }

    /** 원형 아바타 (이름 첫 글자) */
    private static class Avatar extends JComponent {
        private String text = "?";
        private Color color = Theme.PRIMARY;

        Avatar(int size) {
            setPreferredSize(new Dimension(size, size));
        }

        void set(String text, Color color) {
            this.text = text;
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(getWidth() > 40 ? new Font("SansSerif", Font.BOLD, 20) : Theme.FONT_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }

    /** 학생 목록 셀 (아바타 + 이름 + ID) */
    private static class StudentCell extends JPanel implements ListCellRenderer<Student> {
        private final Avatar avatar = new Avatar(36);
        private final JLabel name = new JLabel();
        private final JLabel id = new JLabel();

        StudentCell() {
            super(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            JPanel text = Theme.panel(new GridLayout(2, 1));
            name.setFont(Theme.FONT_BOLD);
            name.setForeground(Theme.TEXT);
            id.setFont(Theme.FONT_SMALL);
            id.setForeground(Theme.TEXT_SUB);
            text.add(name);
            text.add(id);
            add(avatar, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Student> list, Student s, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            name.setText(s.getName());
            id.setText("ID: " + s.getStudentId());
            avatar.set(initialOf(s.getName()), avatarColor(s.getName()));
            setBackground(isSelected ? new Color(232, 236, 252) : Color.WHITE);
            return this;
        }
    }
}