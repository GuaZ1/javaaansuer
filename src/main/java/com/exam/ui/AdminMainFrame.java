package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 管理员主界面
 */
public class AdminMainFrame extends JFrame {

    private Admin admin;

    public AdminMainFrame(Admin admin) {
        this.admin = admin;
        initComponents();
    }

    private void initComponents() {
        setTitle("在线答题练习系统 - " + admin.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);
        ThemeUtil.styleFrame(this);

        JPanel topBar = ThemeUtil.createTopBar(
                admin.getName() + " | 管理员ID：" + admin.getAdminId(),
                () -> { DataManager.getInstance().saveAll(); this.dispose(); new LoginFrame().setVisible(true); }
        );
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        ThemeUtil.styleTabbedPane(tabbedPane);
        tabbedPane.addTab("用户管理", createUserPanel());
        tabbedPane.addTab("题库管理", createQuestionPanel());
        tabbedPane.addTab("全局统计", createStatsPanel());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createUserPanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        JLabel label = new JLabel("用户列表");
        label.setFont(ThemeUtil.FONT_SUBTITLE);
        label.setForeground(ThemeUtil.PRIMARY);
        panel.add(label, BorderLayout.NORTH);

        String[] columns = {"用户名", "姓名", "角色", "学号/工号", "班级/部门"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        List<User> users = DataManager.getInstance().getAllUsers();
        for (User u : users) {
            String extra1 = "", extra2 = "";
            if (u instanceof Student) { extra1 = ((Student) u).getStudentId(); extra2 = ((Student) u).getClassName(); }
            else if (u instanceof Teacher) { extra1 = ((Teacher) u).getTeacherId(); extra2 = ((Teacher) u).getDepartment(); }
            else if (u instanceof Admin) { extra1 = ((Admin) u).getAdminId(); extra2 = "-"; }
            model.addRow(new Object[]{u.getUsername(), u.getName(), u.getRole(), extra1, extra2});
        }

        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addStudentBtn = new JButton("添加学生");
        ThemeUtil.styleSuccessButton(addStudentBtn);
        addStudentBtn.addActionListener(e -> showAddUserDialog("学生"));

        JButton addTeacherBtn = new JButton("添加教师");
        ThemeUtil.stylePrimaryButton(addTeacherBtn);
        addTeacherBtn.addActionListener(e -> showAddUserDialog("教师"));

        JButton deleteBtn = new JButton("删除用户");
        ThemeUtil.styleDangerButton(deleteBtn);
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            User u = users.get(row);
            if (u.getUsername().equals("admin")) { JOptionPane.showMessageDialog(this, "不能删除默认管理员", "提示", JOptionPane.WARNING_MESSAGE); return; }
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除用户「" + u.getName() + "」？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { DataManager.getInstance().deleteUser(u.getUsername()); refresh(); }
        });

        JButton resetPwdBtn = new JButton("重置密码");
        ThemeUtil.styleNormalButton(resetPwdBtn);
        resetPwdBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            User u = users.get(row);
            u.setPassword("123456");
            DataManager.getInstance().saveAll();
            JOptionPane.showMessageDialog(this, "已将「" + u.getName() + "」的密码重置为123456", "提示", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnPanel.setBackground(ThemeUtil.BG_WHITE);
        btnPanel.add(addStudentBtn);
        btnPanel.add(addTeacherBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(resetPwdBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showAddUserDialog(String role) {
        JDialog dialog = new JDialog(this, "添加" + role, true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        ThemeUtil.styleDialog(dialog);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeUtil.BG_WHITE);
        panel.setBorder(ThemeUtil.PADDING);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel l1 = new JLabel("用户名："); l1.setFont(ThemeUtil.FONT_NORMAL); panel.add(l1, gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15); ThemeUtil.styleTextField(usernameField); panel.add(usernameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel l2 = new JLabel("姓  名："); l2.setFont(ThemeUtil.FONT_NORMAL); panel.add(l2, gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(15); ThemeUtil.styleTextField(nameField); panel.add(nameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel l3 = new JLabel("密  码："); l3.setFont(ThemeUtil.FONT_NORMAL); panel.add(l3, gbc);
        gbc.gridx = 1;
        JTextField pwdField = new JTextField("123456", 15); ThemeUtil.styleTextField(pwdField); panel.add(pwdField, gbc);
        row++;

        JTextField idField = new JTextField(15); ThemeUtil.styleTextField(idField);
        JTextField extraField = new JTextField(15); ThemeUtil.styleTextField(extraField);

        String idLabel = role.equals("学生") ? "学  号" : "工  号";
        String extraLabel = role.equals("学生") ? "班  级" : "部  门";

        gbc.gridx = 0; gbc.gridy = row;
        JLabel l4 = new JLabel(idLabel + "："); l4.setFont(ThemeUtil.FONT_NORMAL); panel.add(l4, gbc);
        gbc.gridx = 1;
        panel.add(idField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        JLabel l5 = new JLabel(extraLabel + "："); l5.setFont(ThemeUtil.FONT_NORMAL); panel.add(l5, gbc);
        gbc.gridx = 1;
        panel.add(extraField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JButton confirmBtn = new JButton("添加");
        ThemeUtil.stylePrimaryButton(confirmBtn);
        confirmBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String name = nameField.getText().trim();
            String pwd = pwdField.getText().trim();
            String id = idField.getText().trim();
            String extra = extraField.getText().trim();
            if (username.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(dialog, "请填写完整信息", "提示", JOptionPane.WARNING_MESSAGE); return; }
            User user = role.equals("学生") ? new Student(username, pwd, name, id, extra) : new Teacher(username, pwd, name, id, extra);
            if (!DataManager.getInstance().addUser(user)) { JOptionPane.showMessageDialog(dialog, "用户名已存在", "提示", JOptionPane.WARNING_MESSAGE); return; }
            dialog.dispose(); refresh();
        });
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setBackground(ThemeUtil.BG_WHITE);
        btnWrap.add(confirmBtn);
        panel.add(btnWrap, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private JPanel createQuestionPanel() {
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

        JButton deleteBtn = new JButton("删除题库");
        ThemeUtil.styleDangerButton(deleteBtn);
        deleteBtn.addActionListener(e -> {
            int row = bankTable.getSelectedRow();
            if (row < 0) return;
            Exam exam = exams.get(row);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除题库「" + exam.getTitle() + "」？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { DataManager.getInstance().deleteExam(exam.getId()); refresh(); }
        });
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnPanel.setBackground(ThemeUtil.BG_WHITE);
        btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = ThemeUtil.createTabPanel();

        DataManager dm = DataManager.getInstance();
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        statsPanel.setBackground(ThemeUtil.BG_WHITE);
        statsPanel.add(ThemeUtil.createStatCard("用户总数", dm.getAllUsers().size() + ""));
        statsPanel.add(ThemeUtil.createStatCard("学生数", dm.getAllStudents().size() + ""));
        statsPanel.add(ThemeUtil.createStatCard("教师数", dm.getAllTeachers().size() + ""));
        statsPanel.add(ThemeUtil.createStatCard("题库数", dm.getAllExams().size() + ""));
        statsPanel.add(ThemeUtil.createStatCard("练习记录", dm.getAllScoreRecords().size() + ""));
        panel.add(statsPanel, BorderLayout.NORTH);

        String[] columns = {"学生", "题库", "正确", "总题数", "正确率", "等级"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (ScoreRecord r : dm.getAllScoreRecords()) {
            model.addRow(new Object[]{ r.getStudentUsername(), r.getExamTitle(), r.getCorrectCount(), r.getTotalCount(), String.format("%.1f%%", r.getPercentage()), r.getGrade() });
        }

        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void refresh() {
        this.dispose();
        new AdminMainFrame(admin).setVisible(true);
    }
}
