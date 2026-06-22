package com.exam.model;

import java.io.Serializable;

/**
 * 管理员类 - 继承User
 * 特有功能：管理用户、管理题库、查看全局统计
 */
public class Admin extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String adminId;

    public Admin(String username, String password, String name, String adminId) {
        super(username, password, name);
        this.adminId = adminId;
    }

    @Override
    public String getRole() {
        return "管理员";
    }

    @Override
    public String[] getMenuItems() {
        return new String[]{"用户管理", "题库管理", "全局统计", "修改密码", "退出登录"};
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }
}
