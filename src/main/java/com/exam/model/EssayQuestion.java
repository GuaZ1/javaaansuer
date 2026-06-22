package com.exam.model;

import java.util.List;

/**
 * 简答题/主观题 - 继承Question
 * 判分逻辑：关键词匹配
 */
public class EssayQuestion extends Question implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private List<String> keywords;

    public EssayQuestion(String id, String content, String correctAnswer,
                         String subject, String explanation, List<String> keywords) {
        super(id, content, correctAnswer, subject, explanation);
        this.keywords = keywords;
    }

    /**
     * 简答题判分 - 多态体现
     * 关键词全部命中则正确，否则错误
     */
    @Override
    public int checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0;
        if (keywords == null || keywords.isEmpty()) return 0;

        int hitCount = 0;
        String answerUpper = userAnswer.toUpperCase();
        for (String keyword : keywords) {
            if (answerUpper.contains(keyword.toUpperCase())) hitCount++;
        }

        // 至少命中一半关键词算正确
        return hitCount >= Math.ceil(keywords.size() / 2.0) ? 1 : 0;
    }

    @Override
    public String getTypeName() { return "简答题"; }

    @Override
    public String getDisplayText() { return getContent() + "\n（请作答）\n"; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
}
