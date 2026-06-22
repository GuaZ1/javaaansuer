package com.exam.ui;

import com.exam.data.DataManager;
import com.exam.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目管理对话框
 * 左侧题目列表 + 右侧可编辑详情（含答案解析）
 */
public class QuestionManageDialog extends JDialog {

    private Exam exam;
    private JFrame parentFrame;

    private DefaultTableModel qModel;
    private JTable qTable;

    private JPanel detailPanel;
    private JTextField idField;
    private JTextArea contentArea;
    private JTextField subjectField;
    private JTextField answerField;
    private JLabel answerLabel;
    private JTextField[] optionFields;
    private JCheckBox partialScoreCb;
    private JTextField keywordsField;
    private JLabel keywordsLabel;
    private JTextArea explanationArea;
    private JLabel typeLabel;
    private JButton saveBtn;
    private JButton cancelBtn;

    private Question currentQuestion;

    public QuestionManageDialog(JFrame parent, Exam exam) {
        super(parent, "题目管理 - " + exam.getTitle(), true);
        this.parentFrame = parent;
        this.exam = exam;
        initComponents();
    }

    private void initComponents() {
        setSize(1050, 650);
        setLocationRelativeTo(getParent());

        JPanel contentPane = new JPanel(new BorderLayout(0, 0));
        contentPane.setBackground(ThemeUtil.BG_LIGHT);
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ====== 左侧 ======
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(ThemeUtil.BG_WHITE);
        leftPanel.setBorder(ThemeUtil.CARD_BORDER);

        JLabel listTitle = new JLabel("题目列表（" + exam.getQuestions().size() + "题）");
        listTitle.setFont(ThemeUtil.FONT_SUBTITLE);
        listTitle.setForeground(ThemeUtil.PRIMARY);
        leftPanel.add(listTitle, BorderLayout.NORTH);

        String[] columns = {"题型", "内容"};
        qModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        qTable = new JTable(qModel);
        ThemeUtil.styleTable(qTable);
        refreshQuestionTable();
        leftPanel.add(new JScrollPane(qTable), BorderLayout.CENTER);

        JPanel leftBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        leftBtnPanel.setBackground(ThemeUtil.BG_WHITE);

        JButton addBtn = new JButton("添加");
        ThemeUtil.styleSuccessButton(addBtn);
        addBtn.addActionListener(e -> showAddMode());

        JButton deleteBtn = new JButton("删除");
        ThemeUtil.styleDangerButton(deleteBtn);
        deleteBtn.addActionListener(e -> {
            int row = qTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "请先选择一道题目", "提示", JOptionPane.WARNING_MESSAGE); return; }
            Question q = exam.getQuestions().get(row);
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除该题目？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                exam.removeQuestion(q.getId());
                DataManager.getInstance().updateExam(exam);
                currentQuestion = null;
                clearDetailPanel();
                refreshQuestionTable();
            }
        });

        leftBtnPanel.add(addBtn);
        leftBtnPanel.add(deleteBtn);
        leftPanel.add(leftBtnPanel, BorderLayout.SOUTH);

        qTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = qTable.getSelectedRow();
            if (row >= 0) showQuestionDetail(exam.getQuestions().get(row));
        });

        // ====== 右侧 ======
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(ThemeUtil.BG_WHITE);
        rightWrapper.setBorder(ThemeUtil.CARD_BORDER);

        detailPanel = new JPanel(new GridBagLayout());
        detailPanel.setBackground(ThemeUtil.BG_WHITE);
        buildDetailPanel();
        clearDetailPanel();

        rightWrapper.add(new JScrollPane(detailPanel), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightWrapper);
        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.3);
        splitPane.setBorder(null);
        splitPane.setBackground(ThemeUtil.BG_LIGHT);

        contentPane.add(splitPane, BorderLayout.CENTER);
        setContentPane(contentPane);
    }

    private void buildDetailPanel() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.weightx = 1.0;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        typeLabel = new JLabel("请选择一道题目查看详情，或点击[添加]新建题目");
        typeLabel.setFont(ThemeUtil.FONT_SUBTITLE);
        typeLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(typeLabel, gbc);
        row++;

        // 题目ID
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        JLabel idLbl = new JLabel("题目ID："); idLbl.setFont(ThemeUtil.FONT_NORMAL); idLbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(idLbl, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        idField = new JTextField(20); idField.setEditable(false); ThemeUtil.styleTextField(idField);
        detailPanel.add(idField, gbc);
        row++;

        // 题目内容
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel contentLbl = new JLabel("题目内容："); contentLbl.setFont(ThemeUtil.FONT_NORMAL); contentLbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(contentLbl, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        contentArea = new JTextArea(3, 25);
        ThemeUtil.styleTextArea(contentArea);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        detailPanel.add(new JScrollPane(contentArea), gbc);
        row++;

        // 科目
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        JLabel subjectLbl = new JLabel("科目："); subjectLbl.setFont(ThemeUtil.FONT_NORMAL); subjectLbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(subjectLbl, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        subjectField = new JTextField(20); ThemeUtil.styleTextField(subjectField);
        detailPanel.add(subjectField, gbc);
        row++;

        // 正确答案
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        answerLabel = new JLabel("正确答案："); answerLabel.setFont(ThemeUtil.FONT_NORMAL); answerLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(answerLabel, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        answerField = new JTextField(20); ThemeUtil.styleTextField(answerField);
        detailPanel.add(answerField, gbc);
        row++;

        // 选项
        optionFields = new JTextField[4];
        for (int i = 0; i < 4; i++) {
            gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
            JLabel optLbl = new JLabel("选项" + (char) ('A' + i) + "："); optLbl.setFont(ThemeUtil.FONT_NORMAL); optLbl.setForeground(ThemeUtil.TEXT_SECONDARY);
            detailPanel.add(optLbl, gbc);
            gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
            optionFields[i] = new JTextField(20); ThemeUtil.styleTextField(optionFields[i]);
            detailPanel.add(optionFields[i], gbc);
            row++;
        }

        // 多选部分给分
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3; gbc.weightx = 1.0;
        partialScoreCb = new JCheckBox("允许部分给分（多选题）");
        ThemeUtil.styleCheckBox(partialScoreCb);
        detailPanel.add(partialScoreCb, gbc);
        row++;

        // 简答题关键词
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        keywordsLabel = new JLabel("关键词(逗号分隔)："); keywordsLabel.setFont(ThemeUtil.FONT_NORMAL); keywordsLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(keywordsLabel, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        keywordsField = new JTextField(20); ThemeUtil.styleTextField(keywordsField);
        detailPanel.add(keywordsField, gbc);
        row++;

        // 答案解析
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel expLbl = new JLabel("答案解析："); expLbl.setFont(ThemeUtil.FONT_NORMAL); expLbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        detailPanel.add(expLbl, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        explanationArea = new JTextArea(3, 25);
        ThemeUtil.styleTextArea(explanationArea);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        detailPanel.add(new JScrollPane(explanationArea), gbc);
        row++;

        // 按钮
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        btnPanel.setBackground(ThemeUtil.BG_WHITE);
        saveBtn = new JButton("保存");
        ThemeUtil.stylePrimaryButton(saveBtn);
        saveBtn.addActionListener(e -> saveQuestion());

        cancelBtn = new JButton("取消");
        ThemeUtil.styleNormalButton(cancelBtn);
        cancelBtn.addActionListener(e -> {
            if (currentQuestion != null) showQuestionDetail(currentQuestion);
            else clearDetailPanel();
        });

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3; gbc.weightx = 1.0;
        detailPanel.add(btnPanel, gbc);
    }

    private void refreshQuestionTable() {
        qModel.setRowCount(0);
        for (Question q : exam.getQuestions()) {
            qModel.addRow(new Object[]{
                    q.getTypeName(),
                    q.getContent().length() > 25 ? q.getContent().substring(0, 25) + "..." : q.getContent()
            });
        }
    }

    private void showQuestionDetail(Question q) {
        currentQuestion = q;
        typeLabel.setText("题目详情（可编辑）");
        typeLabel.setForeground(ThemeUtil.ACCENT);

        idField.setText(q.getId());
        contentArea.setText(q.getContent());
        subjectField.setText(q.getSubject());
        explanationArea.setText(q.getExplanation() != null ? q.getExplanation() : "");

        boolean isChoice = (q instanceof ChoiceQuestion);
        boolean isMulti = (q instanceof MultiChoiceQuestion);
        boolean isEssay = (q instanceof EssayQuestion);
        boolean isJudge = (q instanceof JudgeQuestion);

        answerLabel.setVisible(!isJudge);
        answerField.setVisible(!isJudge);
        if (!isJudge) answerField.setText(q.getCorrectAnswer());
        else answerField.setText("");

        for (JTextField f : optionFields) f.setVisible(isChoice);
        setLabelVisible("选项", isChoice);

        if (isChoice) {
            ChoiceQuestion cq = (ChoiceQuestion) q;
            for (int i = 0; i < 4; i++) optionFields[i].setText(i < cq.getOptions().size() ? cq.getOptions().get(i) : "");
        }

        partialScoreCb.setVisible(isMulti);
        if (isMulti) partialScoreCb.setSelected(((MultiChoiceQuestion) q).isPartialScore());

        keywordsField.setVisible(isEssay);
        keywordsLabel.setVisible(isEssay);
        if (isEssay) keywordsField.setText(String.join(",", ((EssayQuestion) q).getKeywords()));

        saveBtn.setText("保存修改");
        detailPanel.revalidate();
        detailPanel.repaint();
    }

    private void showAddMode() {
        currentQuestion = null;
        typeLabel.setText("添加新题目");
        typeLabel.setForeground(ThemeUtil.PRIMARY);

        idField.setText("Q" + System.currentTimeMillis());
        contentArea.setText("");
        subjectField.setText(exam.getSubject());
        answerField.setText("");
        explanationArea.setText("");

        String[] questionTypes = {"单选题", "多选题", "填空题", "判断题", "简答题"};
        String type = (String) JOptionPane.showInputDialog(this, "请选择题目类型：", "添加题目",
                JOptionPane.PLAIN_MESSAGE, null, questionTypes, questionTypes[0]);
        if (type == null) return;

        boolean isChoice = type.equals("单选题") || type.equals("多选题");
        boolean isMulti = type.equals("多选题");
        boolean isEssay = type.equals("简答题");
        boolean isJudge = type.equals("判断题");

        answerLabel.setVisible(!isJudge);
        answerField.setVisible(!isJudge);

        for (JTextField f : optionFields) { f.setVisible(isChoice); f.setText(""); }
        setLabelVisible("选项", isChoice);

        partialScoreCb.setVisible(isMulti);
        partialScoreCb.setSelected(true);

        keywordsField.setVisible(isEssay);
        keywordsLabel.setVisible(isEssay);
        keywordsField.setText("");

        typeLabel.putClientProperty("questionType", type);
        saveBtn.setText("添加题目");
        detailPanel.revalidate();
        detailPanel.repaint();
    }

    private void clearDetailPanel() {
        typeLabel.setText("请选择一道题目查看详情，或点击[添加]新建题目");
        typeLabel.setForeground(ThemeUtil.TEXT_SECONDARY);
        idField.setText("");
        contentArea.setText("");
        subjectField.setText("");
        answerField.setText("");
        answerLabel.setVisible(true);
        answerField.setVisible(true);
        explanationArea.setText("");
        for (JTextField f : optionFields) { f.setText(""); f.setVisible(false); }
        partialScoreCb.setVisible(false);
        keywordsField.setVisible(false);
        keywordsLabel.setVisible(false);
        keywordsField.setText("");
        saveBtn.setText("保存");
        currentQuestion = null;
    }

    private void saveQuestion() {
        String content = contentArea.getText().trim();
        String answer = answerField.isVisible() ? answerField.getText().trim() : "对";
        String explanation = explanationArea.getText().trim();

        if (content.isEmpty()) { JOptionPane.showMessageDialog(this, "题目内容不能为空", "提示", JOptionPane.WARNING_MESSAGE); return; }
        if (answerField.isVisible() && answer.isEmpty()) { JOptionPane.showMessageDialog(this, "正确答案不能为空", "提示", JOptionPane.WARNING_MESSAGE); return; }

        String subject = subjectField.getText().trim();

        if (currentQuestion != null) {
            String type = currentQuestion.getTypeName();
            String id = currentQuestion.getId();
            Question newQuestion = buildQuestion(type, id, content, answer, subject, explanation);
            if (newQuestion == null) return;
            exam.removeQuestion(id);
            exam.addQuestion(newQuestion);
            DataManager.getInstance().updateExam(exam);
            currentQuestion = newQuestion;
            showQuestionDetail(newQuestion);
        } else {
            String type = (String) typeLabel.getClientProperty("questionType");
            if (type == null) { JOptionPane.showMessageDialog(this, "请先选择题目类型", "提示", JOptionPane.WARNING_MESSAGE); return; }
            String id = idField.getText().trim();
            Question newQuestion = buildQuestion(type, id, content, answer, subject, explanation);
            if (newQuestion == null) return;
            exam.addQuestion(newQuestion);
            DataManager.getInstance().updateExam(exam);
            currentQuestion = newQuestion;
        }

        refreshQuestionTable();
        JOptionPane.showMessageDialog(this, "保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private Question buildQuestion(String type, String id, String content, String answer, String subject, String explanation) {
        switch (type) {
            case "单选题":
                List<String> options = new ArrayList<>();
                for (JTextField f : optionFields) if (f.isVisible()) options.add(f.getText().trim());
                if (options.isEmpty()) { JOptionPane.showMessageDialog(this, "请填写选项", "提示", JOptionPane.WARNING_MESSAGE); return null; }
                return new ChoiceQuestion(id, content, answer, subject, explanation, options);
            case "多选题":
                List<String> mOptions = new ArrayList<>();
                for (JTextField f : optionFields) if (f.isVisible()) mOptions.add(f.getText().trim());
                if (mOptions.isEmpty()) { JOptionPane.showMessageDialog(this, "请填写选项", "提示", JOptionPane.WARNING_MESSAGE); return null; }
                return new MultiChoiceQuestion(id, content, answer, subject, explanation, mOptions, partialScoreCb.isSelected());
            case "填空题":
                return new FillBlankQuestion(id, content, answer, subject, explanation);
            case "判断题":
                return new JudgeQuestion(id, content, answer, subject, explanation);
            case "简答题":
                List<String> keywords = java.util.Arrays.asList(keywordsField.getText().trim().split("[,，]"));
                return new EssayQuestion(id, content, answer, subject, explanation, keywords);
            default:
                return null;
        }
    }

    private void setLabelVisible(String text, boolean visible) {
        for (Component c : detailPanel.getComponents()) {
            if (c instanceof JLabel) {
                String label = ((JLabel) c).getText();
                if (label != null && label.contains(text)) c.setVisible(visible);
            }
        }
    }
}
