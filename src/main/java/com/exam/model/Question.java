package com.exam.model;

import java.io.Serializable;

/**
 * 题目抽象基类 - 体现封装、继承、多态
 * 封装：正确答案私有化，外部只能通过checkAnswer()判分
 * 继承：ChoiceQuestion等子类继承此类
 * 多态：checkAnswer()抽象方法，不同题型判分逻辑不同
 */
public abstract class Question implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String content;
    private String correctAnswer;
    private String subject;
    private String explanation;

    public Question(String id, String content, String correctAnswer, String subject, String explanation) {
        this.id = id;
        this.content = content;
        this.correctAnswer = correctAnswer;
        this.subject = subject;
        this.explanation = explanation;
    }

    /**
     * 判分方法 - 多态核心：不同题型有不同的判分逻辑
     * @param userAnswer 用户答案
     * @return 是否正确（1=正确, 0=错误）
     */
    public abstract int checkAnswer(String userAnswer);

    /**
     * 获取题型名称 - 多态体现
     */
    public abstract String getTypeName();

    /**
     * 获取题目展示文本（含选项等） - 多态体现
     */
    public abstract String getDisplayText();

    /**
     * 验证答案是否完全正确
     */
    public boolean isCorrect(String userAnswer) {
        return checkAnswer(userAnswer) == 1;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    @Override
    public String toString() {
        return "[" + getTypeName() + "] " + content;
    }
}
