package com.exam.model;

import java.util.Arrays;
import java.util.List;

/**
 * 多选题 - 继承ChoiceQuestion（is-a关系：多选题是一种选择题）
 * 扩展了单选题的判分逻辑：支持部分给分
 */
public class MultiChoiceQuestion extends ChoiceQuestion implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private boolean partialScore;

    public MultiChoiceQuestion(String id, String content, String correctAnswer,
                               String subject, String explanation, List<String> options, boolean partialScore) {
        super(id, content, correctAnswer, subject, explanation, options);
        this.partialScore = partialScore;
    }

    /**
     * 多选题判分逻辑 - 多态体现：重写父类的checkAnswer
     * 完全正确：1
     * 部分正确且允许部分给分：1（算对）
     * 选错或未选：0
     */
    @Override
    public int checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0;

        String[] correctArr = getCorrectAnswer().trim().toUpperCase().split("");
        String[] userArr = userAnswer.trim().toUpperCase().split("");

        List<String> correctList = Arrays.asList(correctArr);
        List<String> userList = Arrays.asList(userArr);

        // 检查是否有错误选项
        for (String u : userList) {
            if (!correctList.contains(u)) return 0;
        }

        // 完全正确
        if (userList.size() == correctList.size() && userList.containsAll(correctList)) return 1;

        // 部分正确
        if (partialScore && userList.size() < correctList.size()) return 1;

        return 0;
    }

    @Override
    public String getTypeName() { return "多选题"; }

    @Override
    public String getDisplayText() { return super.getDisplayText() + "（多选）\n"; }

    public boolean isPartialScore() { return partialScore; }
    public void setPartialScore(boolean partialScore) { this.partialScore = partialScore; }
}
