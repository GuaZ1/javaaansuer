package com.exam.model;

/**
 * 判断题 - 继承Question
 * 判分逻辑：答案为"对"/"错"
 */
public class JudgeQuestion extends Question implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public JudgeQuestion(String id, String content, String correctAnswer, String subject, String explanation) {
        super(id, content, correctAnswer, subject, explanation);
    }

    @Override
    public int checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0;
        boolean userBool = parseBool(userAnswer.trim());
        boolean correctBool = parseBool(getCorrectAnswer().trim());
        return userBool == correctBool ? 1 : 0;
    }

    private boolean parseBool(String s) {
        s = s.toUpperCase();
        return "对".equals(s) || "是".equals(s) || "Y".equals(s) || "T".equals(s) || "√".equals(s) || "TRUE".equals(s);
    }

    @Override
    public String getTypeName() { return "判断题"; }

    @Override
    public String getDisplayText() { return getContent() + "\n（对 / 错）\n"; }
}
