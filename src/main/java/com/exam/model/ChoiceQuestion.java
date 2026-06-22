package com.exam.model;

import java.util.List;

/**
 * 单选题 - 继承Question
 * 判分逻辑：答案完全匹配才正确
 */
public class ChoiceQuestion extends Question implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private List<String> options;

    public ChoiceQuestion(String id, String content, String correctAnswer, String subject, String explanation, List<String> options) {
        super(id, content, correctAnswer, subject, explanation);
        this.options = options;
    }

    @Override
    public int checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0;
        if (userAnswer.trim().equalsIgnoreCase(getCorrectAnswer().trim())) return 1;
        return 0;
    }

    @Override
    public String getTypeName() { return "单选题"; }

    @Override
    public String getDisplayText() {
        StringBuilder sb = new StringBuilder();
        sb.append(getContent()).append("\n");
        char label = 'A';
        for (String option : options) {
            sb.append(label++).append(". ").append(option).append("\n");
        }
        return sb.toString();
    }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
}
