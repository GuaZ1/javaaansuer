package com.exam.data;

import com.exam.model.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据管理器 - 文件序列化存储
 * 封装体现：所有数据操作通过此类进行，外部不直接操作文件
 * 单例模式：保证全局只有一个数据管理器
 */
public class DataManager {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.dat";
    private static final String EXAMS_FILE = DATA_DIR + File.separator + "exams.dat";
    private static final String SCORES_FILE = DATA_DIR + File.separator + "scores.dat";

    private static DataManager instance;

    private List<User> users;
    private List<Exam> exams;
    private List<ScoreRecord> scoreRecords;

    private DataManager() {
        users = new ArrayList<>();
        exams = new ArrayList<>();
        scoreRecords = new ArrayList<>();
        loadData();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // ==================== 用户管理 ====================

    public boolean addUser(User user) {
        for (User u : users) {
            if (u.getUsername().equals(user.getUsername())) return false;
        }
        users.add(user);
        saveUsers();
        return true;
    }

    public User findUser(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) return u;
        }
        return null;
    }

    public User findUserByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) return u;
        }
        return null;
    }

    public boolean deleteUser(String username) {
        boolean removed = users.removeIf(u -> u.getUsername().equals(username));
        if (removed) saveUsers();
        return removed;
    }

    public List<User> getAllUsers() { return new ArrayList<>(users); }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        for (User u : users) { if (u instanceof Student) students.add((Student) u); }
        return students;
    }

    public List<Teacher> getAllTeachers() {
        List<Teacher> teachers = new ArrayList<>();
        for (User u : users) { if (u instanceof Teacher) teachers.add((Teacher) u); }
        return teachers;
    }

    // ==================== 题库管理 ====================

    public void addExam(Exam exam) { exams.add(exam); saveExams(); }

    public boolean deleteExam(String examId) {
        boolean removed = exams.removeIf(e -> e.getId().equals(examId));
        if (removed) saveExams();
        return removed;
    }

    public List<Exam> getAllExams() { return new ArrayList<>(exams); }

    public Exam findExamById(String id) {
        for (Exam e : exams) { if (e.getId().equals(id)) return e; }
        return null;
    }

    public void updateExam(Exam exam) {
        for (int i = 0; i < exams.size(); i++) {
            if (exams.get(i).getId().equals(exam.getId())) { exams.set(i, exam); break; }
        }
        saveExams();
    }

    // ==================== 成绩管理 ====================

    public void addScoreRecord(ScoreRecord record) {
        scoreRecords.add(record);
        User user = findUserByUsername(record.getStudentUsername());
        if (user instanceof Student) ((Student) user).addScoreRecord(record);
        saveScores();
        saveUsers();
    }

    public List<ScoreRecord> getAllScoreRecords() { return new ArrayList<>(scoreRecords); }

    public List<ScoreRecord> getScoresByStudent(String username) {
        List<ScoreRecord> result = new ArrayList<>();
        for (ScoreRecord r : scoreRecords) { if (r.getStudentUsername().equals(username)) result.add(r); }
        return result;
    }

    public List<ScoreRecord> getScoresByExam(String examId) {
        List<ScoreRecord> result = new ArrayList<>();
        for (ScoreRecord r : scoreRecords) { if (r.getExamId().equals(examId)) result.add(r); }
        return result;
    }

    // ==================== 持久化 ====================

    @SuppressWarnings("unchecked")
    private void loadData() {
        ensureDataDir();
        users = loadFromFile(USERS_FILE);
        exams = loadFromFile(EXAMS_FILE);
        scoreRecords = loadFromFile(SCORES_FILE);
        if (users.isEmpty()) initDefaultData();
    }

    private <T> List<T> loadFromFile(String filepath) {
        File file = new File(filepath);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            @SuppressWarnings("unchecked") List<T> data = (List<T>) ois.readObject();
            return data;
        } catch (Exception e) { return new ArrayList<>(); }
    }

    private void saveUsers() { saveToFile(users, USERS_FILE); }
    private void saveExams() { saveToFile(exams, EXAMS_FILE); }
    private void saveScores() { saveToFile(scoreRecords, SCORES_FILE); }

    private <T> void saveToFile(List<T> data, String filepath) {
        ensureDataDir();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            oos.writeObject(data);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    private void initDefaultData() {
        users.add(new Admin("admin", "admin123", "系统管理员", "A001"));
        Teacher teacher = new Teacher("teacher1", "123456", "张老师", "T001", "计算机系");
        users.add(teacher);
        users.add(new Student("student1", "123456", "李同学", "S001", "计科2101"));

        Exam javaExam = new Exam("B001", "Java基础练习", "Java", teacher.getTeacherId());

        java.util.List<String> options1 = new java.util.ArrayList<>(java.util.Arrays.asList("封装", "继承", "多态", "以上都是"));
        javaExam.addQuestion(new ChoiceQuestion("Q001", "面向对象的三大特征不包括以下哪项？",
                "D", "Java", "面向对象的三大特征是封装、继承、多态，'以上都是'不是特征之一", options1));

        java.util.List<String> options2 = new java.util.ArrayList<>(java.util.Arrays.asList("封装", "继承", "多态", "抽象"));
        javaExam.addQuestion(new MultiChoiceQuestion("Q002", "以下哪些是面向对象的特征？（多选）",
                "ABCD", "Java", "封装、继承、多态是三大特征，抽象也是面向对象的重要概念", options2, true));

        javaExam.addQuestion(new FillBlankQuestion("Q003", "Java中所有类的根类是______。",
                "Object", "Java", "Object类是Java类层次结构的根，所有类都直接或间接继承自Object"));

        javaExam.addQuestion(new JudgeQuestion("Q004", "Java支持多重继承（一个类继承多个类）。",
                "错", "Java", "Java不支持类的多重继承，但可以通过实现多个接口来达到类似效果"));

        javaExam.addQuestion(new EssayQuestion("Q005", "请简述Java中多态的概念及其实现方式。",
                "多态是指同一操作作用于不同对象产生不同行为",
                "Java", "多态通过父类引用指向子类对象，并调用子类重写的方法来实现",
                java.util.Arrays.asList("多态", "重写", "父类引用", "子类对象")));

        exams.add(javaExam);
        teacher.addCreatedExam(javaExam.getId());

        saveUsers();
        saveExams();
    }

    public void saveAll() { saveUsers(); saveExams(); saveScores(); }
}
