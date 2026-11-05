package view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * 에듀 플랫(Edu Flat)의 메인 사용자 인터페이스 화면
 */
public class MainFrame extends JFrame {

    // 공통 디자인 요소 (폰트 및 색상)
    private final Font MAIN_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    private final Color BG_COLOR = new Color(245, 247, 250); // 연한 배경색
    private final Color PANEL_BG_COLOR = Color.WHITE;

    public MainFrame() {
        // 시스템 기본 Look and Feel 적용 (더 깔끔한 UI 제공)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Student Grade Management System - Edu Flat");
        setSize(1050, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);

        // 메인 레이아웃 설정 (좌우 분할)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(280);
        splitPane.setDividerSize(5);
        splitPane.setBorder(null);

        // ==========================================
        // 1. 좌측: 학생 목록 패널
        // ==========================================
        JPanel studentListPanel = new JPanel(new BorderLayout(10, 10));
        studentListPanel.setBackground(PANEL_BG_COLOR);
        studentListPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(15, 15, 15, 10),
                createCustomTitledBorder("Students")
        ));

        JTextField searchField = new JTextField("Search by name or ID...");
        searchField.setFont(MAIN_FONT);
        searchField.setPreferredSize(new Dimension(0, 35));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        studentListPanel.add(searchField, BorderLayout.NORTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        listModel.addElement("Emma Johnson");
        listModel.addElement("Liam Smith");
        listModel.addElement("Olivia Brown");
        listModel.addElement("Noah Williams");

        JList<String> studentList = new JList<>(listModel);
        studentListPanel.add(new JScrollPane(studentList), BorderLayout.CENTER);

        // 학생 추가/삭제 버튼 패널
        JPanel listBtnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        listBtnPanel.setBackground(PANEL_BG_COLOR);
        JButton btnAddStudent = createStyledButton("Add");
        JButton btnDeleteStudent = createStyledButton("Delete");
        listBtnPanel.add(btnAddStudent);
        listBtnPanel.add(btnDeleteStudent);
        studentListPanel.add(listBtnPanel, BorderLayout.SOUTH);

        // [이벤트] 학생 추가 로직
        btnAddStudent.addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(this, "Enter new student name:", "Add Student", JOptionPane.PLAIN_MESSAGE);
            if (newName != null && !newName.trim().isEmpty()) {
                listModel.addElement(newName); // UI 리스트에 추가
                System.out.println("[Controller 호출] addStudent(" + newName + ")");
            }
        });

        // [이벤트] 학생 삭제 로직
        btnDeleteStudent.addActionListener(e -> {
            int selectedIndex = studentList.getSelectedIndex();
            if (selectedIndex != -1) {
                String selectedName = listModel.getElementAt(selectedIndex);
                int confirm = JOptionPane.showConfirmDialog(this, "'" + selectedName + "' 학생을 정말 삭제하시겠습니까?", "Delete Student", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    listModel.remove(selectedIndex); // UI 리스트에서 제거
                    System.out.println("[Controller 호출] removeStudent(" + selectedName + ")");
                }
            } else {
                JOptionPane.showMessageDialog(this, "삭제할 학생을 목록에서 먼저 선택해주세요.", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        // ==========================================
        // 2. 우측: 상세 정보 탭 패널
        // ==========================================
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(MAIN_FONT);
        tabbedPane.setBorder(new EmptyBorder(15, 5, 15, 15));
        tabbedPane.setBackground(BG_COLOR);

        // ------------------------------------------
        // 2-0. 학생 통합 정보 탭 (Student Profile)
        // ------------------------------------------
        JPanel profilePanel = new JPanel(new BorderLayout());
        profilePanel.setBackground(PANEL_BG_COLOR);
        profilePanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel profileForm = new JPanel(new GridLayout(4, 2, 15, 25));
        profileForm.setBackground(PANEL_BG_COLOR);
        
        addFormField(profileForm, "Student ID:", new JTextField("S001"));
        addFormField(profileForm, "Personal Info:", new JTextField("Emma Johnson (10th Grade, Class A)"));
        addFormField(profileForm, "Attendance:", new JComboBox<>(new String[]{"Present", "Absent", "Tardy"}));
        
        JCheckBox assignmentCheck = new JCheckBox("Submitted", true);
        assignmentCheck.setBackground(PANEL_BG_COLOR);
        assignmentCheck.setFont(MAIN_FONT);
        addFormField(profileForm, "Assignment:", assignmentCheck);

        profilePanel.add(profileForm, BorderLayout.NORTH);

        JPanel profileBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        profileBtnPanel.setBackground(PANEL_BG_COLOR);
        profileBtnPanel.add(createStyledButton("Update Profile"));
        profilePanel.add(profileBtnPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("  Profile  ", profilePanel);

        // ------------------------------------------
        // 2-1. 성적 입력/수정 탭 (Grade Input)
        // ------------------------------------------
        JPanel gradeInputPanel = new JPanel(new BorderLayout());
        gradeInputPanel.setBackground(PANEL_BG_COLOR);
        gradeInputPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 입력 폼 영역
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 20));
        formPanel.setBackground(PANEL_BG_COLOR);
        
        addFormField(formPanel, "Subject:", new JComboBox<>(new String[]{"Mathematics", "Science", "English", "History"}));
        addFormField(formPanel, "Term:", new JComboBox<>(new String[]{"Spring 2025", "Fall 2024"}));
        addFormField(formPanel, "Grade:", new JTextField("92"));
        addFormField(formPanel, "Date:", new JTextField("2025-04-23"));

        JLabel optionsLabel = new JLabel("Options:");
        optionsLabel.setFont(MAIN_FONT);
        formPanel.add(optionsLabel);
        
        JPanel checkPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        checkPanel.setBackground(PANEL_BG_COLOR);
        checkPanel.add(createStyledCheckBox("Include in GPA", true));
        checkPanel.add(createStyledCheckBox("Extra Credit", false));
        checkPanel.add(createStyledCheckBox("Late Submission", false));
        formPanel.add(checkPanel);

        gradeInputPanel.add(formPanel, BorderLayout.NORTH);

        // 하단 버튼 영역
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(PANEL_BG_COLOR);
        btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        btnPanel.add(createStyledButton("Save Grade"));
        btnPanel.add(createStyledButton("Clear"));
        gradeInputPanel.add(btnPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("  Grade Input  ", gradeInputPanel);

        // ------------------------------------------
        // 2-2. 성적 추이 그래프 탭 (Grade Trends)
        // ------------------------------------------
        JPanel trendPanel = new JPanel(new BorderLayout(15, 15));
        trendPanel.setBackground(PANEL_BG_COLOR);
        trendPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 상단: 차트 영역 (JFreeChart 연동)
        JPanel chartPlaceholder = new JPanel(new BorderLayout());
        chartPlaceholder.setBackground(PANEL_BG_COLOR);
        chartPlaceholder.setBorder(createCustomTitledBorder("Grade Trends (All Subjects)"));
        chartPlaceholder.setPreferredSize(new Dimension(0, 300));

        // JFreeChart 데이터셋 생성
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(86, "Mathematics", "Fall 2024");
        dataset.addValue(78, "History", "Spring 2025");
        dataset.addValue(85, "English", "Spring 2025");
        dataset.addValue(88, "Science", "Spring 2025");
        dataset.addValue(92, "Mathematics", "Spring 2025");

        // JFreeChart 객체 생성
        JFreeChart lineChart = ChartFactory.createLineChart(
                "Grades for Emma Johnson", // 차트 제목
                "Term",                    // X축 라벨
                "Grade",                   // Y축 라벨
                dataset                    // 데이터셋
        );
        lineChart.setBackgroundPaint(Color.WHITE);

        // ChartPanel 생성 및 추가
        ChartPanel chartPanel = new ChartPanel(lineChart);
        chartPanel.setBackground(Color.WHITE);
        chartPlaceholder.add(chartPanel, BorderLayout.CENTER);

        trendPanel.add(chartPlaceholder, BorderLayout.NORTH);

        // 하단: 성적 기록 테이블 (Grades for Emma Johnson)
        String[] columns = {"Date", "Subject", "Grade", "Term", "Notes"};
        Object[][] data = {
                {"2025-04-23", "Mathematics", 92, "Spring 2025", "-"},
                {"2025-04-20", "Science", 88, "Spring 2025", "-"},
                {"2025-04-18", "English", 85, "Spring 2025", "-"},
                {"2025-04-15", "History", 78, "Spring 2025", "-"},
                {"2024-12-10", "Mathematics", 86, "Fall 2024", "-"}
        };
        javax.swing.table.DefaultTableModel tableModel = new javax.swing.table.DefaultTableModel(data, columns);
        JTable table = new JTable(tableModel);
        table.setFont(MAIN_FONT);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        
        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        trendPanel.add(tableScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("  Grade Trends  ", trendPanel);

        // ------------------------------------------
        // 2-3. 취약점 분석 탭 (Analysis)
        // ------------------------------------------
        JPanel analysisPanel = new JPanel(new GridLayout(2, 1, 20, 20));
        analysisPanel.setBackground(PANEL_BG_COLOR);
        analysisPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 취약점 리포트 영역
        JPanel reportPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        reportPanel.setBackground(PANEL_BG_COLOR);
        reportPanel.setBorder(BorderFactory.createCompoundBorder(
                createCustomTitledBorder("Vulnerability Analysis Report"),
                new EmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel lblStudent = new JLabel("Student: Emma Johnson (S001)");
        lblStudent.setFont(MAIN_FONT);
        reportPanel.add(lblStudent);
        reportPanel.add(new JLabel("<html><font color='#D32F2F' size='4'><b>Vulnerable Subject: Mathematics</b></font></html>"));
        reportPanel.add(new JLabel("<html><font color='#D32F2F' size='4'><b>Vulnerable Type: Geometry (Unit 4)</b></font></html>"));
        analysisPanel.add(reportPanel);

        // 목표 진행률 영역
        JPanel goalPanel = new JPanel(new BorderLayout(10, 15));
        goalPanel.setBackground(PANEL_BG_COLOR);
        goalPanel.setBorder(BorderFactory.createCompoundBorder(
                createCustomTitledBorder("Data-Driven Goal Management"),
                new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lblGoal = new JLabel("Goal: Complete 5 Math Wrong Answer Notes");
        lblGoal.setFont(MAIN_FONT);
        goalPanel.add(lblGoal, BorderLayout.NORTH);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(100); // 100% 달성 시뮬레이션
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("SansSerif", Font.BOLD, 14));
        progressBar.setForeground(new Color(67, 160, 71)); // 차분한 녹색
        progressBar.setPreferredSize(new Dimension(0, 30));
        goalPanel.add(progressBar, BorderLayout.CENTER);

        JLabel eventLabel = new JLabel("🎉 [EVENT] Goal 100% Achieved! Congratulations!", SwingConstants.CENTER);
        eventLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        eventLabel.setForeground(new Color(25, 118, 210)); // 파란색 강조
        goalPanel.add(eventLabel, BorderLayout.SOUTH);

        analysisPanel.add(goalPanel);

        tabbedPane.addTab("  Analysis  ", analysisPanel);
        
        // 최종 조립
        splitPane.setLeftComponent(studentListPanel);
        splitPane.setRightComponent(tabbedPane);
        add(splitPane);
    }

    // --------------------------------------------------------
    // UI 생성을 돕는 유틸리티 메서드들
    // --------------------------------------------------------
    
    private void addFormField(JPanel parent, String labelText, JComponent inputComponent) {
        JLabel label = new JLabel(labelText);
        label.setFont(MAIN_FONT);
        parent.add(label);
        
        if (inputComponent instanceof JTextField || inputComponent instanceof JComboBox) {
            inputComponent.setFont(MAIN_FONT);
            inputComponent.setPreferredSize(new Dimension(0, 35));
        }
        parent.add(inputComponent);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(MAIN_FONT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        return button;
    }

    private JCheckBox createStyledCheckBox(String text, boolean selected) {
        JCheckBox checkBox = new JCheckBox(text, selected);
        checkBox.setBackground(PANEL_BG_COLOR);
        checkBox.setFont(MAIN_FONT);
        return checkBox;
    }

    private TitledBorder createCustomTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)), 
                title
        );
        border.setTitleFont(TITLE_FONT);
        border.setTitleColor(new Color(50, 50, 50));
        return border;
    }
}