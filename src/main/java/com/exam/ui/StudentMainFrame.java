package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 学生主界面
 */
public class StudentMainFrame extends JFrame {

    private Student student;

    public StudentMainFrame(Student student) {
        this.student = student;
        initComponents();
    }

    private void initComponents() {
        setTitle("在线答题练习系统 - " + student.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);
        ThemeUtil.styleFrame(this);

        JPanel topBar = ThemeUtil.createTopBar(
                student.getName() + " | 学号：" + student.getStudentId() + " | 班级：" + student.getClassName(),
                () -> { DataManager.getInstance().saveAll(); this.dispose(); new LoginFrame().setVisible(true); }
        );
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        ThemeUtil.styleTabbedPane(tabbedPane);
        tabbedPane.addTab("题库练习", createPracticePanel());
        tabbedPane.addTab("我的成绩", createScorePanel());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createPracticePanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        JLabel label = new JLabel("选择题库开始练习");
        label.setFont(ThemeUtil.FONT_SUBTITLE);
        label.setForeground(ThemeUtil.PRIMARY);
        panel.add(label, BorderLayout.NORTH);

        String[] columns = {"题库名称", "科目", "题目数", "练习次数"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        List<Exam> exams = DataManager.getInstance().getAllExams();
        for (Exam exam : exams) {
            int practiceCount = 0;
            for (ScoreRecord r : DataManager.getInstance().getScoresByStudent(student.getUsername())) {
                if (r.getExamId().equals(exam.getId())) practiceCount++;
            }
            model.addRow(new Object[]{ exam.getTitle(), exam.getSubject(), exam.getQuestions().size(), practiceCount + "次" });
        }

        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton startBtn = new JButton("开始练习");
        ThemeUtil.stylePrimaryButton(startBtn);
        startBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "请先选择一个题库", "提示", JOptionPane.WARNING_MESSAGE); return; }
            PracticeFrame pf = new PracticeFrame(student, exams.get(row), this);
            pf.setVisible(true);
            this.setEnabled(false);
        });

        JButton refreshBtn = new JButton("刷新");
        ThemeUtil.styleNormalButton(refreshBtn);
        refreshBtn.addActionListener(e -> { this.dispose(); new StudentMainFrame(student).setVisible(true); });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(ThemeUtil.BG_WHITE);
        btnPanel.add(startBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createScorePanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        JLabel label = new JLabel("我的练习成绩");
        label.setFont(ThemeUtil.FONT_SUBTITLE);
        label.setForeground(ThemeUtil.PRIMARY);
        panel.add(label, BorderLayout.NORTH);

        String[] columns = {"题库名称", "正确", "总题数", "正确率", "等级"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (ScoreRecord r : DataManager.getInstance().getScoresByStudent(student.getUsername())) {
            model.addRow(new Object[]{ r.getExamTitle(), r.getCorrectCount(), r.getTotalCount(), String.format("%.1f%%", r.getPercentage()), r.getGrade() });
        }

        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public void onPracticeFinished() {
        this.setEnabled(true);
        this.dispose();
        new StudentMainFrame(student).setVisible(true);
    }
}
