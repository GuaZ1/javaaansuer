package com.exam.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 题库类 - 体现封装和多态
 * 封装：题目列表、题库信息私有化，通过方法访问
 * 多态：calculateCorrectCount()统一调用question.checkAnswer()，不同题型自动调用各自实现
 */
public class Exam implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String subject;
    private String creatorId;
    private List<Question> questions;

    public Exam(String id, String title, String subject, String creatorId) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.creatorId = creatorId;
        this.questions = new ArrayList<>();
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }

    public void removeQuestion(String questionId) {
        questions.removeIf(q -> q.getId().equals(questionId));
    }

    /**
     * 批量判分 - 多态体现：统一调用question.checkAnswer()，不同题型自动调用各自实现
     */
    public int calculateCorrectCount(List<String> userAnswers) {
        int correct = 0;
        for (int i = 0; i < questions.size() && i < userAnswers.size(); i++) {
            if (questions.get(i).checkAnswer(userAnswers.get(i)) == 1) correct++;
        }
        return correct;
    }

    /**
     * 即时反馈：答完一题立即显示结果 + 答案解析
     */
    public String getInstantFeedback(int questionIndex, String userAnswer) {
        List<Question> qs = getQuestions();
        if (questionIndex < 0 || questionIndex >= qs.size()) return "无效的题目索引";
        Question q = qs.get(questionIndex);
        boolean correct = q.isCorrect(userAnswer);
        StringBuilder sb = new StringBuilder();
        if (correct) {
            sb.append("回答正确！");
        } else {
            sb.append("回答错误，正确答案：").append(q.getCorrectAnswer());
        }
        if (q.getExplanation() != null && !q.getExplanation().isEmpty()) {
            sb.append("  |  解析：").append(q.getExplanation());
        }
        return sb.toString();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getCreatorId() { return creatorId; }
    public List<Question> getQuestions() { return new ArrayList<>(questions); }

    @Override
    public String toString() {
        return title + " - " + questions.size() + "题";
    }
}
