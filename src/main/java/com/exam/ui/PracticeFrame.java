package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 练习界面
 * 左侧：小方块答题卡（填色状态）+ 统计
 * 右侧：题目 + 作答（答完锁定）+ 解析
 */
public class PracticeFrame extends JFrame {

    private Student student;
    private Exam exam;
    private StudentMainFrame parentFrame;

    private List<Question> questions;
    private List<String> answers;
    private List<Boolean> answered; // 是否已提交答案
    private int currentIndex = 0;

    private JLabel[] questionButtons;
    private JPanel questionNavPanel;

    private JLabel progressLabel;
    private JTextArea questionArea;
    private JPanel answerPanel;
    private JLabel feedbackLabel;
    private JTextArea explanationArea;
    private JButton prevBtn;
    private JButton nextBtn;
    private JButton submitBtn;

    private JLabel correctCountLabel;
    private JLabel wrongCountLabel;
    private JLabel unansweredCountLabel;

    public PracticeFrame(Student student, Exam exam, StudentMainFrame parentFrame) {
        this.student = student;
        this.exam = exam;
        this.parentFrame = parentFrame;
        this.questions = exam.getQuestions();
        this.answers = new ArrayList<>();
        this.answered = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) { answers.add(""); answered.add(false); }
        initComponents();
    }

    private void initComponents() {
        setTitle("练习 - " + exam.getTitle());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);
        ThemeUtil.styleFrame(this);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int confirm = showConfirmDialog("确定要结束练习吗？");
                if (confirm == JOptionPane.YES_OPTION) finishPractice();
            }
        });

        // 顶部栏
        JPanel topBar = ThemeUtil.createTopBar(
                exam.getTitle() + " | 练习模式",
                () -> { int c = showConfirmDialog("确定要结束练习吗？"); if (c == JOptionPane.YES_OPTION) finishPractice(); }
        );
        add(topBar, BorderLayout.NORTH);

        // ====== 左侧：答题卡 ======
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(ThemeUtil.BG_WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeUtil.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        leftPanel.setPreferredSize(new Dimension(180, 0));

        JLabel navTitle = new JLabel("答题卡");
        navTitle.setFont(ThemeUtil.FONT_SUBTITLE);
        navTitle.setForeground(ThemeUtil.PRIMARY);
        navTitle.setHorizontalAlignment(SwingConstants.CENTER);
        leftPanel.add(navTitle, BorderLayout.NORTH);

        // 统计区
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 3, 3));
        statsPanel.setBackground(ThemeUtil.BG_WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        correctCountLabel = new JLabel();
        correctCountLabel.setFont(ThemeUtil.FONT_SMALL);
        correctCountLabel.setForeground(ThemeUtil.ACCENT);
        correctCountLabel.setIcon(createColorIcon(ThemeUtil.ACCENT));

        wrongCountLabel = new JLabel();
        wrongCountLabel.setFont(ThemeUtil.FONT_SMALL);
        wrongCountLabel.setForeground(ThemeUtil.DANGER);
        wrongCountLabel.setIcon(createColorIcon(ThemeUtil.DANGER));

        unansweredCountLabel = new JLabel();
        unansweredCountLabel.setFont(ThemeUtil.FONT_SMALL);
        unansweredCountLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        unansweredCountLabel.setIcon(createColorIcon(ThemeUtil.BORDER_COLOR));

        statsPanel.add(correctCountLabel);
        statsPanel.add(wrongCountLabel);
        statsPanel.add(unansweredCountLabel);
        leftPanel.add(statsPanel, BorderLayout.SOUTH);

        // 小方块答题卡
        questionNavPanel = new JPanel();
        int cols = 5;
        int rows = (int) Math.ceil(questions.size() * 1.0 / cols);
        questionNavPanel.setLayout(new GridLayout(rows, cols, 4, 4));
        questionNavPanel.setBackground(ThemeUtil.BG_WHITE);
        questionNavPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        questionButtons = new JLabel[questions.size()];
        for (int i = 0; i < questions.size(); i++) {
            final int idx = i;
            JLabel lbl = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
            lbl.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            lbl.setOpaque(true);
            lbl.setBackground(ThemeUtil.BG_LIGHT);
            lbl.setForeground(ThemeUtil.TEXT_PRIMARY);
            lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
            lbl.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR, 1));
            lbl.setPreferredSize(new Dimension(28, 28));
            lbl.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) { showQuestion(idx); }
            });
            questionButtons[i] = lbl;
            questionNavPanel.add(lbl);
        }

        JScrollPane navScroll = new JScrollPane(questionNavPanel);
        navScroll.setBorder(null);
        navScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(navScroll, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // ====== 右侧：题目+作答+解析 ======
        JPanel rightPanel = new JPanel(new BorderLayout(10, 8));
        rightPanel.setBackground(ThemeUtil.BG_WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(12, 18, 8, 18));

        progressLabel = new JLabel();
        progressLabel.setFont(ThemeUtil.FONT_NORMAL);
        progressLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        rightPanel.add(progressLabel, BorderLayout.NORTH);

        // 题目区
        questionArea = new JTextArea(5, 40);
        questionArea.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        questionArea.setBackground(new Color(245, 248, 252));
        questionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        rightPanel.add(questionArea, BorderLayout.CENTER);

        // 下方：作答+反馈+解析
        JPanel bottomSection = new JPanel(new BorderLayout(6, 6));
        bottomSection.setBackground(ThemeUtil.BG_WHITE);

        answerPanel = new JPanel(new BorderLayout());
        answerPanel.setBackground(ThemeUtil.BG_WHITE);
        answerPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR, 1, true),
                "作答区", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP,
                ThemeUtil.FONT_NORMAL, ThemeUtil.PRIMARY
        ));
        bottomSection.add(answerPanel, BorderLayout.NORTH);

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(ThemeUtil.FONT_NORMAL);
        feedbackLabel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        bottomSection.add(feedbackLabel, BorderLayout.CENTER);

        // 解析区
        explanationArea = new JTextArea(2, 40);
        explanationArea.setFont(ThemeUtil.FONT_NORMAL);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setEditable(false);
        explanationArea.setBackground(new Color(255, 253, 245));
        explanationArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(230, 200, 100), 1, true),
                        "答案解析", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP,
                        ThemeUtil.FONT_SMALL, new Color(180, 150, 30)
                ),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        explanationArea.setVisible(false);
        bottomSection.add(explanationArea, BorderLayout.SOUTH);

        rightPanel.add(bottomSection, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        // 底部按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(ThemeUtil.BG_WHITE);

        prevBtn = new JButton("上一题");
        ThemeUtil.styleNormalButton(prevBtn);
        prevBtn.addActionListener(e -> navigate(-1));

        nextBtn = new JButton("下一题");
        ThemeUtil.styleNormalButton(nextBtn);
        nextBtn.addActionListener(e -> navigate(1));

        submitBtn = new JButton("结束练习");
        ThemeUtil.styleDangerButton(submitBtn);
        submitBtn.addActionListener(e -> {
            int confirm = showConfirmDialog("确定要结束练习吗？");
            if (confirm == JOptionPane.YES_OPTION) finishPractice();
        });

        bottomPanel.add(prevBtn);
        bottomPanel.add(nextBtn);
        bottomPanel.add(submitBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        showQuestion(0);
        updateStats();
    }

    private Icon createColorIcon(Color color) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) { g.setColor(color); g.fillRect(x, y + 2, 12, 12); }
            @Override public int getIconWidth() { return 12; }
            @Override public int getIconHeight() { return 12; }
        };
    }

    private void showQuestion(int index) {
        currentIndex = index;
        Question q = questions.get(index);
        boolean isAnswered = answered.get(index);

        progressLabel.setText("第 " + (index + 1) + " / " + questions.size() + " 题  |  " + q.getTypeName());
        questionArea.setText(q.getDisplayText());

        // 高亮当前题号
        for (int i = 0; i < questionButtons.length; i++) {
            JLabel lbl = questionButtons[i];
            if (i == index) {
                lbl.setBorder(BorderFactory.createLineBorder(ThemeUtil.PRIMARY, 2));
            } else {
                lbl.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR, 1));
            }
        }

        answerPanel.removeAll();

        if (isAnswered) {
            // 已答：显示只读结果
            showReadOnlyAnswer(index, q);
        } else {
            // 未答：显示可交互的答题区
            showInteractiveAnswer(index, q);
        }

        prevBtn.setEnabled(index > 0);
        nextBtn.setEnabled(index < questions.size() - 1);

        answerPanel.revalidate();
        answerPanel.repaint();
    }

    /** 显示可交互的答题区 */
    private void showInteractiveAnswer(int index, Question q) {
        feedbackLabel.setText(" ");
        feedbackLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        explanationArea.setVisible(false);

        if (q instanceof ChoiceQuestion) {
            ChoiceQuestion cq = (ChoiceQuestion) q;
            if (cq instanceof MultiChoiceQuestion) {
                JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 4, 4));
                optionsPanel.setBackground(ThemeUtil.BG_WHITE);
                List<JCheckBox> checkBoxes = new ArrayList<>();
                char label = 'A';
                for (String option : cq.getOptions()) {
                    JCheckBox cb = new JCheckBox(label + ". " + option);
                    cb.setFont(ThemeUtil.FONT_NORMAL);
                    cb.setBackground(ThemeUtil.BG_WHITE);
                    checkBoxes.add(cb);
                    optionsPanel.add(cb);
                    label++;
                }
                answerPanel.add(optionsPanel, BorderLayout.NORTH);

                JButton confirmBtn = new JButton("确认作答");
                ThemeUtil.stylePrimaryButton(confirmBtn);
                confirmBtn.addActionListener(e -> {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < checkBoxes.size(); i++) if (checkBoxes.get(i).isSelected()) sb.append((char) ('A' + i));
                    if (sb.length() == 0) { JOptionPane.showMessageDialog(this, "请选择答案", "提示", JOptionPane.WARNING_MESSAGE); return; }
                    answers.set(index, sb.toString());
                    answered.set(index, true);
                    onAnswerChanged(index);
                });

                JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
                btnWrap.setBackground(ThemeUtil.BG_WHITE);
                btnWrap.add(confirmBtn);
                answerPanel.add(btnWrap, BorderLayout.SOUTH);
            } else {
                ButtonGroup group = new ButtonGroup();
                JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 4, 4));
                optionsPanel.setBackground(ThemeUtil.BG_WHITE);
                char label = 'A';
                for (String option : cq.getOptions()) {
                    JRadioButton rb = new JRadioButton(label + ". " + option);
                    rb.setFont(ThemeUtil.FONT_NORMAL);
                    rb.setBackground(ThemeUtil.BG_WHITE);
                    group.add(rb);
                    optionsPanel.add(rb);
                    final char lbl = label;
                    rb.addActionListener(e -> {
                        answers.set(index, String.valueOf(lbl));
                        answered.set(index, true);
                        onAnswerChanged(index);
                    });
                    label++;
                }
                answerPanel.add(optionsPanel, BorderLayout.NORTH);
            }
        } else if (q instanceof JudgeQuestion) {
            ButtonGroup group = new ButtonGroup();
            JPanel judgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
            judgePanel.setBackground(ThemeUtil.BG_WHITE);
            JRadioButton trueBtn = new JRadioButton("对"); trueBtn.setFont(ThemeUtil.FONT_NORMAL); trueBtn.setBackground(ThemeUtil.BG_WHITE);
            JRadioButton falseBtn = new JRadioButton("错"); falseBtn.setFont(ThemeUtil.FONT_NORMAL); falseBtn.setBackground(ThemeUtil.BG_WHITE);
            group.add(trueBtn); group.add(falseBtn);
            judgePanel.add(trueBtn); judgePanel.add(falseBtn);
            trueBtn.addActionListener(e -> { answers.set(index, "对"); answered.set(index, true); onAnswerChanged(index); });
            falseBtn.addActionListener(e -> { answers.set(index, "错"); answered.set(index, true); onAnswerChanged(index); });
            answerPanel.add(judgePanel, BorderLayout.NORTH);
        } else if (q instanceof EssayQuestion) {
            JTextArea textArea = new JTextArea(4, 30);
            ThemeUtil.styleTextArea(textArea);
            textArea.setLineWrap(true);
            answerPanel.add(new JScrollPane(textArea), BorderLayout.NORTH);

            JButton confirmBtn = new JButton("确认作答");
            ThemeUtil.stylePrimaryButton(confirmBtn);
            confirmBtn.addActionListener(e -> {
                String text = textArea.getText().trim();
                if (text.isEmpty()) { JOptionPane.showMessageDialog(this, "请填写答案", "提示", JOptionPane.WARNING_MESSAGE); return; }
                answers.set(index, text);
                answered.set(index, true);
                onAnswerChanged(index);
            });

            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
            btnWrap.setBackground(ThemeUtil.BG_WHITE);
            btnWrap.add(confirmBtn);
            answerPanel.add(btnWrap, BorderLayout.SOUTH);
        } else {
            JTextField textField = new JTextField(30);
            ThemeUtil.styleTextField(textField);
            JPanel tfPanel = new JPanel(new BorderLayout(5, 5));
            tfPanel.setBackground(ThemeUtil.BG_WHITE);
            tfPanel.add(textField, BorderLayout.NORTH);

            JButton confirmBtn = new JButton("确认作答");
            ThemeUtil.stylePrimaryButton(confirmBtn);
            confirmBtn.addActionListener(e -> {
                String text = textField.getText().trim();
                if (text.isEmpty()) { JOptionPane.showMessageDialog(this, "请填写答案", "提示", JOptionPane.WARNING_MESSAGE); return; }
                answers.set(index, text);
                answered.set(index, true);
                onAnswerChanged(index);
            });

            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
            btnWrap.setBackground(ThemeUtil.BG_WHITE);
            btnWrap.add(confirmBtn);
            tfPanel.add(btnWrap, BorderLayout.SOUTH);
            answerPanel.add(tfPanel, BorderLayout.NORTH);
        }
    }

    /** 显示只读的已答结果 */
    private void showReadOnlyAnswer(int index, Question q) {
        String answer = answers.get(index);
        boolean correct = q.isCorrect(answer);

        // 显示用户答案
        JPanel resultPanel = new JPanel(new BorderLayout(5, 5));
        resultPanel.setBackground(ThemeUtil.BG_WHITE);

        JLabel userAnswerLabel = new JLabel("你的答案：" + answer);
        userAnswerLabel.setFont(ThemeUtil.FONT_NORMAL);
        userAnswerLabel.setForeground(correct ? ThemeUtil.ACCENT : ThemeUtil.DANGER);
        resultPanel.add(userAnswerLabel, BorderLayout.NORTH);

        if (!correct) {
            JLabel correctLabel = new JLabel("正确答案：" + q.getCorrectAnswer());
            correctLabel.setFont(ThemeUtil.FONT_NORMAL);
            correctLabel.setForeground(ThemeUtil.ACCENT);
            resultPanel.add(correctLabel, BorderLayout.CENTER);
        }

        JLabel statusLabel = new JLabel(correct ? "[正确]" : "[错误]");
        statusLabel.setFont(ThemeUtil.FONT_SUBTITLE);
        statusLabel.setForeground(correct ? ThemeUtil.ACCENT : ThemeUtil.DANGER);
        resultPanel.add(statusLabel, BorderLayout.SOUTH);

        answerPanel.add(resultPanel, BorderLayout.NORTH);

        // 反馈
        feedbackLabel.setText(correct ? "回答正确！" : "回答错误");
        feedbackLabel.setForeground(correct ? ThemeUtil.ACCENT : ThemeUtil.DANGER);

        // 解析
        String exp = q.getExplanation();
        if (exp != null && !exp.isEmpty()) {
            explanationArea.setText(exp);
            explanationArea.setVisible(true);
        } else {
            explanationArea.setVisible(false);
        }
    }

    private void onAnswerChanged(int index) {
        updateQuestionButton(index);
        updateStats();
        showQuestion(index); // 刷新为只读模式
        checkAllAnswered();
    }

    private void updateQuestionButton(int index) {
        JLabel lbl = questionButtons[index];
        if (!answered.get(index)) {
            lbl.setBackground(ThemeUtil.BG_LIGHT);
            lbl.setForeground(ThemeUtil.TEXT_PRIMARY);
        } else if (questions.get(index).isCorrect(answers.get(index))) {
            lbl.setBackground(ThemeUtil.ACCENT);
            lbl.setForeground(Color.WHITE);
        } else {
            lbl.setBackground(ThemeUtil.DANGER);
            lbl.setForeground(Color.WHITE);
        }
    }

    private void updateStats() {
        int correct = 0, wrong = 0, unanswered = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (!answered.get(i)) unanswered++;
            else if (questions.get(i).isCorrect(answers.get(i))) correct++;
            else wrong++;
        }
        correctCountLabel.setText(" 正确：" + correct);
        wrongCountLabel.setText(" 错误：" + wrong);
        unansweredCountLabel.setText(" 未答：" + unanswered);
    }

    private void checkAllAnswered() {
        for (int i = 0; i < questions.size(); i++) {
            if (!answered.get(i)) return;
        }
        SwingUtilities.invokeLater(() -> {
            int confirm = showConfirmDialog("所有题目已作答完毕！\n是否结束练习查看结果？");
            if (confirm == JOptionPane.YES_OPTION) finishPractice();
        });
    }

    private void navigate(int direction) {
        int newIndex = currentIndex + direction;
        if (newIndex >= 0 && newIndex < questions.size()) showQuestion(newIndex);
    }

    private void finishPractice() {
        ScoreRecord record = new ScoreRecord(student.getUsername(), exam.getId(), exam.getTitle(), questions.size());
        for (int i = 0; i < questions.size(); i++) {
            record.addAnswer(answers.get(i), questions.get(i).checkAnswer(answers.get(i)));
        }
        DataManager.getInstance().addScoreRecord(record);
        showResultDialog(record);
        this.dispose();
        parentFrame.onPracticeFinished();
    }

    private void showResultDialog(ScoreRecord record) {
        JDialog dialog = new JDialog(this, "练习结果", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(ThemeUtil.BG_WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeUtil.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(420, 80));
        JLabel headerLabel = new JLabel("练习结束", SwingConstants.CENTER);
        headerLabel.setFont(ThemeUtil.FONT_TITLE);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(ThemeUtil.BG_WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel scoreTitle = new JLabel("正确数"); scoreTitle.setFont(ThemeUtil.FONT_NORMAL); scoreTitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        contentPanel.add(scoreTitle, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel scoreValue = new JLabel(record.getCorrectCount() + " / " + record.getTotalCount() + " 题");
        scoreValue.setFont(new Font("微软雅黑", Font.BOLD, 22));
        scoreValue.setForeground(ThemeUtil.PRIMARY);
        contentPanel.add(scoreValue, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel pctTitle = new JLabel("正确率"); pctTitle.setFont(ThemeUtil.FONT_NORMAL); pctTitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        contentPanel.add(pctTitle, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel pctValue = new JLabel(String.format("%.1f%%", record.getPercentage()));
        pctValue.setFont(new Font("微软雅黑", Font.BOLD, 22));
        pctValue.setForeground(record.getPercentage() >= 60 ? ThemeUtil.ACCENT : ThemeUtil.DANGER);
        contentPanel.add(pctValue, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel gradeTitle = new JLabel("等级"); gradeTitle.setFont(ThemeUtil.FONT_NORMAL); gradeTitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        contentPanel.add(gradeTitle, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JLabel gradeValue = new JLabel(record.getGrade());
        gradeValue.setFont(new Font("微软雅黑", Font.BOLD, 22));
        gradeValue.setForeground(ThemeUtil.PRIMARY);
        contentPanel.add(gradeValue, gbc);
        row++;

        int correct = record.getCorrectCount();
        int wrong = record.getTotalCount() - correct;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.weightx = 1.0;
        JPanel statCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        statCards.setBackground(ThemeUtil.BG_WHITE);
        statCards.add(ThemeUtil.createStatCard("正确", correct + ""));
        statCards.add(ThemeUtil.createStatCard("错误", wrong + ""));
        statCards.add(ThemeUtil.createStatCard("总计", questions.size() + ""));
        contentPanel.add(statCards, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JButton okBtn = new JButton("确  定");
        ThemeUtil.stylePrimaryButton(okBtn);
        okBtn.setPreferredSize(new Dimension(160, 40));
        okBtn.addActionListener(e -> dialog.dispose());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setBackground(ThemeUtil.BG_WHITE);
        btnWrap.add(okBtn);
        contentPanel.add(btnWrap, gbc);

        panel.add(contentPanel, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private int showConfirmDialog(String message) {
        Object[] options = {"确 定", "取 消"};
        return JOptionPane.showOptionDialog(this, message, "确认",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
    }
}
