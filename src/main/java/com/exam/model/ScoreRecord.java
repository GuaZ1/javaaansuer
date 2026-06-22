package com.exam.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 练习记录类 - 封装体现
 * 记录信息私有化，通过方法访问和计算
 */
public class ScoreRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String studentUsername;
    private String examId;
    private String examTitle;
    private List<String> answers;
    private List<Boolean> correctList;
    private int correctCount;
    private int totalCount;
    private long submitTime;

    public ScoreRecord(String studentUsername, String examId, String examTitle, int totalCount) {
        this.studentUsername = studentUsername;
        this.examId = examId;
        this.examTitle = examTitle;
        this.totalCount = totalCount;
        this.answers = new ArrayList<>();
        this.correctList = new ArrayList<>();
        this.correctCount = 0;
        this.submitTime = System.currentTimeMillis();
    }

    public void addAnswer(String answer, int checkResult) {
        answers.add(answer);
        boolean correct = (checkResult == 1);
        correctList.add(correct);
        if (correct) correctCount++;
    }

    public double getPercentage() {
        if (totalCount == 0) return 0;
        return (double) correctCount / totalCount * 100;
    }

    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "优秀";
        if (pct >= 80) return "良好";
        if (pct >= 70) return "中等";
        if (pct >= 60) return "及格";
        return "不及格";
    }

    // Getters
    public String getStudentUsername() { return studentUsername; }
    public String getExamId() { return examId; }
    public String getExamTitle() { return examTitle; }
    public List<String> getAnswers() { return new ArrayList<>(answers); }
    public List<Boolean> getCorrectList() { return new ArrayList<>(correctList); }
    public int getCorrectCount() { return correctCount; }
    public int getTotalCount() { return totalCount; }
    public long getSubmitTime() { return submitTime; }

    @Override
    public String toString() {
        return examTitle + " - " + correctCount + "/" + totalCount + " (" + getGrade() + ")";
    }
}
