package com.exam.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生类 - 继承User
 * 特有功能：参加考试、查看成绩
 */
public class Student extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String studentId;
    private String className;
    private List<ScoreRecord> scoreRecords;

    public Student(String username, String password, String name, String studentId, String className) {
        super(username, password, name);
        this.studentId = studentId;
        this.className = className;
        this.scoreRecords = new ArrayList<>();
    }

    public void addScoreRecord(ScoreRecord record) {
        scoreRecords.add(record);
    }

    public List<ScoreRecord> getScoreRecords() {
        return new ArrayList<>(scoreRecords); // 封装：返回副本，防止外部直接修改
    }

    @Override
    public String getRole() {
        return "学生";
    }

    @Override
    public String[] getMenuItems() {
        return new String[]{"参加考试", "查看成绩", "修改密码", "退出登录"};
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
