package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 教师主界面
 */
public class TeacherMainFrame extends JFrame {

    private Teacher teacher;

    public TeacherMainFrame(Teacher teacher) {
        this.teacher = teacher;
        initComponents();
    }

    private void initComponents() {
        setTitle("在线答题练习系统 - " + teacher.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);
        ThemeUtil.styleFrame(this);

        JPanel topBar = ThemeUtil.createTopBar(
                teacher.getName() + " | 工号：" + teacher.getTeacherId() + " | " + teacher.getDepartment(),
                () -> { DataManager.getInstance().saveAll(); this.dispose(); new LoginFrame().setVisible(true); }
        );
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        ThemeUtil.styleTabbedPane(tabbedPane);
        tabbedPane.addTab("管理题库", createQuestionBankPanel());
        tabbedPane.addTab("成绩统计", createStatsPanel());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createQuestionBankPanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        JLabel label = new JLabel("题库列表");
        label.setFont(ThemeUtil.FONT_SUBTITLE);
        label.setForeground(ThemeUtil.PRIMARY);
        panel.add(label, BorderLayout.NORTH);

        String[] bankColumns = {"题库ID", "题库名称", "科目", "题目数"};
        DefaultTableModel bankModel = new DefaultTableModel(bankColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        List<Exam> exams = DataManager.getInstance().getAllExams();
        for (Exam exam : exams) {
            bankModel.addRow(new Object[]{ exam.getId(), exam.getTitle(), exam.getSubject(), exam.getQuestions().size() });
        }

        JTable bankTable = new JTable(bankModel);
        ThemeUtil.styleTable(bankTable);
        panel.add(new JScrollPane(bankTable), BorderLayout.CENTER);

        bankTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = bankTable.getSelectedRow();
                    if (row >= 0) new QuestionManageDialog(TeacherMainFrame.this, exams.get(row)).setVisible(true);
                }
            }
        });

        JButton createBankBtn = new JButton("创建题库");
        ThemeUtil.styleSuccessButton(createBankBtn);
        createBankBtn.addActionListener(e -> showCreateBankDialog());

        JButton manageBtn = new JButton("题目管理");
        ThemeUtil.stylePrimaryButton(manageBtn);
        manageBtn.addActionListener(e -> {
            int row = bankTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "请先选择一个题库", "提示", JOptionPane.WARNING_MESSAGE); return; }
            new QuestionManageDialog(this, exams.get(row)).setVisible(true);
        });

        JButton deleteBankBtn = new JButton("删除题库");
        ThemeUtil.styleDangerButton(deleteBankBtn);
        deleteBankBtn.addActionListener(e -> {
            int row = bankTable.getSelectedRow();
            if (row < 0) return;
            Exam exam = exams.get(row);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除题库「" + exam.getTitle() + "」？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { DataManager.getInstance().deleteExam(exam.getId()); refresh(); }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(ThemeUtil.BG_WHITE);
        btnPanel.add(createBankBtn);
        btnPanel.add(manageBtn);
        btnPanel.add(deleteBankBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showCreateBankDialog() {
        JDialog dialog = new JDialog(this, "创建题库", true);
        dialog.setSize(420, 240);
        dialog.setLocationRelativeTo(this);
        ThemeUtil.styleDialog(dialog);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeUtil.BG_WHITE);
        panel.setBorder(ThemeUtil.PADDING);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel t1 = new JLabel("题库名称："); t1.setFont(ThemeUtil.FONT_NORMAL); panel.add(t1, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField titleField = new JTextField(15); ThemeUtil.styleTextField(titleField); panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel t2 = new JLabel("科    目："); t2.setFont(ThemeUtil.FONT_NORMAL); panel.add(t2, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField subjectField = new JTextField(15); ThemeUtil.styleTextField(subjectField); panel.add(subjectField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton confirmBtn = new JButton("创建");
        ThemeUtil.stylePrimaryButton(confirmBtn);
        confirmBtn.addActionListener(e2 -> {
            String title = titleField.getText().trim();
            String subject = subjectField.getText().trim();
            if (title.isEmpty() || subject.isEmpty()) { JOptionPane.showMessageDialog(dialog, "请填写完整信息", "提示", JOptionPane.WARNING_MESSAGE); return; }
            String examId = "B" + System.currentTimeMillis();
            Exam exam = new Exam(examId, title, subject, teacher.getTeacherId());
            teacher.addCreatedExam(examId);
            DataManager.getInstance().addExam(exam);
            dialog.dispose();
            refresh();
        });
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setBackground(ThemeUtil.BG_WHITE);
        btnWrap.add(confirmBtn);
        panel.add(btnWrap, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private JPanel createStatsPanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        JLabel label = new JLabel("学生练习成绩统计");
        label.setFont(ThemeUtil.FONT_SUBTITLE);
        label.setForeground(ThemeUtil.PRIMARY);
        panel.add(label, BorderLayout.NORTH);

        String[] columns = {"学生", "题库", "正确", "总题数", "正确率", "等级"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (ScoreRecord r : DataManager.getInstance().getAllScoreRecords()) {
            model.addRow(new Object[]{ r.getStudentUsername(), r.getExamTitle(), r.getCorrectCount(), r.getTotalCount(), String.format("%.1f%%", r.getPercentage()), r.getGrade() });
        }

        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void refresh() {
        this.dispose();
        new TeacherMainFrame(teacher).setVisible(true);
    }
}
