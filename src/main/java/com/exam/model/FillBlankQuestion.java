package com.exam.model;

/**
 * 填空题 - 继承Question
 * 判分逻辑：忽略大小写和首尾空格进行匹配
 */
public class FillBlankQuestion extends Question implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public FillBlankQuestion(String id, String content, String correctAnswer, String subject, String explanation) {
        super(id, content, correctAnswer, subject, explanation);
    }

    @Override
    public int checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0;
        if (userAnswer.trim().equalsIgnoreCase(getCorrectAnswer().trim())) return 1;
        return 0;
    }

    @Override
    public String getTypeName() { return "填空题"; }

    @Override
    public String getDisplayText() { return getContent() + "\n（请填写答案）\n"; }
}
