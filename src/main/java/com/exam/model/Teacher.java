package com.exam.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 教师类 - 继承User
 * 特有功能：创建试卷、管理题目、批改主观题、查看统计
 */
public class Teacher extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String teacherId;
    private String department;
    private List<String> createdExamIds;

    public Teacher(String username, String password, String name, String teacherId, String department) {
        super(username, password, name);
        this.teacherId = teacherId;
        this.department = department;
        this.createdExamIds = new ArrayList<>();
    }

    public void addCreatedExam(String examId) {
        createdExamIds.add(examId);
    }

    public List<String> getCreatedExamIds() {
        return new ArrayList<>(createdExamIds);
    }

    @Override
    public String getRole() {
        return "教师";
    }

    @Override
    public String[] getMenuItems() {
        return new String[]{"创建试卷", "管理题库", "批改主观题", "查看成绩统计", "修改密码", "退出登录"};
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
