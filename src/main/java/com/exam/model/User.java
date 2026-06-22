package com.exam.model;

import java.io.Serializable;

/**
 * 用户抽象基类 - 体现封装和继承
 * 封装：用户名、密码等字段私有化，通过getter/setter访问
 * 继承：Student、Teacher、Admin继承此类
 * 多态：showMenu()抽象方法，不同角色显示不同菜单
 */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String name;

    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    /**
     * 验证密码 - 封装体现：密码不对外暴露，只提供验证方法
     */
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    /**
     * 获取角色标识 - 多态体现：不同子类返回不同角色
     */
    public abstract String getRole();

    /**
     * 显示操作菜单 - 多态体现：不同角色显示不同功能菜单
     */
    public abstract String[] getMenuItems();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return getRole() + ": " + name + " (" + username + ")";
    }
}
