package com.exam;

import com.exam.ui.LoginFrame;

import javax.swing.*;

/**
 * 系统主入口
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // 使用默认外观
            }
            new LoginFrame().setVisible(true);
        });
    }
}
