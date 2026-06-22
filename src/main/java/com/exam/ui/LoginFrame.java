package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * 登录界面 - 美化版
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("在线答题练习系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        ThemeUtil.styleFrame(this);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(ThemeUtil.BG_WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // ====== 顶部蓝色区域 ======
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeUtil.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(460, 110));

        JLabel titleLabel = new JLabel("在线答题练习系统", SwingConstants.CENTER);
        titleLabel.setFont(ThemeUtil.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JLabel subtitleLabel = new JLabel("Online Practice System", SwingConstants.CENTER);
        subtitleLabel.setFont(ThemeUtil.FONT_SMALL);
        subtitleLabel.setForeground(new Color(200, 220, 240));
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ====== 中间表单区域 ======
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ThemeUtil.BG_WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(35, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        // 用户名
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel userLabel = new JLabel("用户名");
        userLabel.setFont(ThemeUtil.FONT_NORMAL);
        userLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        formPanel.add(userLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        ThemeUtil.styleTextField(usernameField);
        formPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel pwdLabel = new JLabel("密码");
        pwdLabel.setFont(ThemeUtil.FONT_NORMAL);
        pwdLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        formPanel.add(pwdLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        ThemeUtil.styleTextField(passwordField);
        formPanel.add(passwordField, gbc);

        // 登录按钮
        gbc.gridx = 0; gbc.gridy = 4; gbc.insets = new Insets(20, 5, 5, 5);
        JButton loginButton = new JButton("登  录");
        ThemeUtil.stylePrimaryButton(loginButton);
        loginButton.setPreferredSize(new Dimension(200, 42));
        loginButton.addActionListener(this::onLogin);
        formPanel.add(loginButton, gbc);

        // 回车登录
        getRootPane().setDefaultButton(loginButton);
        passwordField.registerKeyboardAction(
                e -> onLogin(null),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_FOCUSED
        );

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // ====== 底部提示 ======
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(ThemeUtil.BG_LIGHT);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        JLabel hintLabel = new JLabel("默认账号: admin/admin123 | teacher1/123456 | student1/123456");
        hintLabel.setFont(ThemeUtil.FONT_SMALL);
        hintLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        bottomPanel.add(hintLabel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void onLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DataManager dm = DataManager.getInstance();
        User user = dm.findUser(username, password);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        this.dispose();
        openMainFrame(user);
    }

    private void openMainFrame(User user) {
        JFrame frame;
        switch (user.getRole()) {
            case "学生":
                frame = new StudentMainFrame((com.exam.model.Student) user);
                break;
            case "教师":
                frame = new TeacherMainFrame((com.exam.model.Teacher) user);
                break;
            case "管理员":
                frame = new AdminMainFrame((com.exam.model.Admin) user);
                break;
            default:
                JOptionPane.showMessageDialog(null, "未知角色", "错误", JOptionPane.ERROR_MESSAGE);
                return;
        }
        frame.setVisible(true);
    }
}
