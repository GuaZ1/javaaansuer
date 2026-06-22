package com.exam.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * 全局 UI 主题工具类
 */
public class ThemeUtil {

    public static final Color PRIMARY = new Color(41, 128, 185);
    public static final Color PRIMARY_DARK = new Color(31, 97, 141);
    public static final Color PRIMARY_LIGHT = new Color(52, 152, 219);
    public static final Color ACCENT = new Color(46, 204, 113);
    public static final Color DANGER = new Color(231, 76, 60);
    public static final Color WARNING = new Color(243, 156, 18);
    public static final Color BG_LIGHT = new Color(245, 248, 250);
    public static final Color BG_WHITE = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    public static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    public static final Color BORDER_COLOR = new Color(220, 225, 230);
    public static final Color TABLE_HEADER_BG = PRIMARY;
    public static final Color TABLE_ROW_ALT = new Color(235, 245, 251);

    public static final Font FONT_TITLE = new Font("微软雅黑", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("微软雅黑", Font.BOLD, 15);
    public static final Font FONT_NORMAL = new Font("微软雅黑", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("微软雅黑", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("微软雅黑", Font.BOLD, 14);
    public static final Font FONT_TABLE = new Font("微软雅黑", Font.PLAIN, 13);
    public static final Font FONT_TABLE_HEADER = new Font("微软雅黑", Font.BOLD, 13);

    public static final Border PADDING = BorderFactory.createEmptyBorder(15, 20, 15, 20);
    public static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(12, 15, 12, 15));

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }

    public static void styleSuccessButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }

    public static void styleDangerButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }

    public static void styleNormalButton(JButton btn) {
        btn.setFont(FONT_NORMAL);
        btn.setBackground(BG_WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static JPanel createTopBar(String info, Runnable onLogout) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY);
        bar.setPreferredSize(new Dimension(0, 50));

        JLabel label = new JLabel("  " + info);
        label.setFont(FONT_NORMAL);
        label.setForeground(Color.WHITE);
        bar.add(label, BorderLayout.WEST);

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setFont(FONT_SMALL);
        logoutBtn.setBackground(PRIMARY_DARK);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setOpaque(true);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        logoutBtn.addActionListener(e -> onLogout.run());

        JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        east.setBackground(PRIMARY);
        east.add(logoutBtn);
        bar.add(east, BorderLayout.EAST);
        return bar;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setGridColor(BORDER_COLOR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(Color.WHITE);
        table.setBackground(BG_WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        // 改为浅色背景 + 深色文字，不再使用白色文字
        header.setBackground(BG_LIGHT);
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    public static JPanel createTitledPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                        title, 1, 2, FONT_SUBTITLE, PRIMARY),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        return panel;
    }

    public static JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(BG_WHITE);
        card.setBorder(CARD_BORDER);

        JLabel l = new JLabel(label, 0);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_SECONDARY);

        JLabel v = new JLabel(value, 0);
        v.setFont(new Font("微软雅黑", Font.BOLD, 28));
        v.setForeground(PRIMARY);

        card.add(l, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(120, 80));
        return card;
    }

    public static void styleTextField(JTextField tf) {
        tf.setFont(FONT_NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    public static void styleTextArea(JTextArea ta) {
        ta.setFont(FONT_NORMAL);
        ta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static void styleTabbedPane(JTabbedPane tp) {
        tp.setFont(FONT_NORMAL);
        tp.setBackground(BG_LIGHT);
        tp.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        tp.setForeground(TEXT_PRIMARY);
        tp.setOpaque(true);
        tp.setUI(new BasicTabbedPaneUI() {
            private final Color SELECT_BG = PRIMARY;
            private final Color SELECT_FG = Color.WHITE;
            private final Color NORMAL_BG = BG_LIGHT;
            private final Color NORMAL_FG = TEXT_PRIMARY;
            private final Color HOVER_BG = new Color(220, 230, 240);

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected) {
                    g2.setColor(SELECT_BG);
                } else if (getRolloverTab() == tabIndex) {
                    g2.setColor(HOVER_BG);
                } else {
                    g2.setColor(NORMAL_BG);
                }
                g2.fillRoundRect(x + 2, y + 2, w - 4, h + 4, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                // 不画描边
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                int width = tabPane.getWidth();
                int height = tabPane.getHeight();
                Insets insets = tabPane.getInsets();
                int x = insets.left;
                int y = insets.top;
                int w = width - insets.right - insets.left;
                int h = height - insets.top - insets.bottom;
                switch (tabPlacement) {
                    case LEFT:   x += calculateTabAreaWidth(tabPlacement, runCount, maxTabWidth); break;
                    case RIGHT:  w -= calculateTabAreaWidth(tabPlacement, runCount, maxTabWidth); break;
                    case BOTTOM: h -= calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight); break;
                    case TOP:
                    default:     y += calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight); break;
                }
                g.setColor(BG_WHITE);
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                g.setFont(font);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(isSelected ? SELECT_FG : NORMAL_FG);
                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect,
                                               boolean isSelected) {
                // 不画焦点虚线
            }
        });
    }

    public static JPanel createTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_WHITE);
        panel.setBorder(PADDING);
        return panel;
    }

    public static void styleDialog(JDialog dlg) {
        dlg.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dlg.getContentPane().setBackground(BG_LIGHT);
    }

    public static void styleFrame(JFrame frm) {
        frm.getContentPane().setBackground(BG_LIGHT);
    }

    public static void styleSpinner(JSpinner sp) {
        sp.setFont(FONT_NORMAL);
    }

    public static void styleCheckBox(JCheckBox cb) {
        cb.setFont(FONT_NORMAL);
        cb.setBackground(BG_WHITE);
    }
}
