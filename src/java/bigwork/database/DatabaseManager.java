package exam_system.src.java.bigwork.database;

import exam_system.src.java.bigwork.model.Student;
// 作者：黎绪鸿
// 负责：数据库管理模块
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class DatabaseManager {
    // 简化连接字符串 - 移除不必要的参数
    private static final String DB_URL = "jdbc:mysql://localhost:3306/exam_system";
    private static final String USER = "root";
    private static final String PASSWORD = "1624870";

    private static boolean driverLoaded = false;

    static {
        loadDriver();
        initializeDatabase();
    }

    private static void loadDriver() {
//        try {
//            // 先尝试加载旧版驱动（兼容性更好）
//            Class.forName("com.mysql.jdbc.Driver");
//            driverLoaded = true;
//            System.out.println("MySQL驱动加载成功: com.mysql.jdbc.Driver");
//        } catch (ClassNotFoundException e) {
            try {
                // 如果旧版驱动失败，尝试加载新版驱动
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
                System.out.println("MySQL驱动加载成功: com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                System.err.println("无法加载任何MySQL驱动: " + ex.getMessage());
                driverLoaded = false;
            }
//        }
    }

    private static void initializeDatabase() {
        if (!driverLoaded) {
            System.err.println("无法初始化数据库: MySQL驱动未加载");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // 创建数据库
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS exam_system");
            stmt.executeUpdate("USE exam_system");

            // 创建表
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS student_scores (" +
                    "id INT PRIMARY KEY, " +
                    "name VARCHAR(50) NOT NULL, " +
                    "score DOUBLE NOT NULL, " +
                    "exam_date DATETIME NOT NULL)");

        } catch (SQLException e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            throw new SQLException("MySQL驱动未加载，无法建立数据库连接");
        }
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("数据库连接测试成功");
            return true;
        } catch (SQLException e) {
            System.err.println("数据库连接测试失败: " + e.getMessage());
            return false;
        }
    }

    public static boolean saveStudent(Student student) {
        if (!driverLoaded) {
            System.err.println("无法保存学生成绩: MySQL驱动未加载");
            return false;
        }

        // 确保 student 对象不为 null
        if (student == null) {
            System.err.println("学生对象为 null，无法保存");
            return false;
        }

        // 确保 examDate 不为 null
        if (student.getExamDate() == null) {
            student.setExamDate(new Date()); // 设置为当前时间
            System.out.println("警告: examDate 为 null，已自动设置为当前时间");
        }

        String sql = "INSERT INTO student_scores(id, name, score, exam_date) VALUES(?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE name=VALUES(name), score=VALUES(score), exam_date=VALUES(exam_date)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, student.getId());
            pstmt.setString(2, student.getName());
            pstmt.setDouble(3, student.getScore());
            pstmt.setTimestamp(4, new Timestamp(student.getExamDate().getTime()));

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("保存学生成绩失败: " + e.getMessage());
            return false;
        }
    }

    public static List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();

        if (!driverLoaded) {
            System.err.println("无法获取学生成绩: MySQL驱动未加载");
            return students;
        }

        String sql = "SELECT id, name, score, exam_date FROM student_scores ORDER BY exam_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setScore(rs.getDouble("score"));
                student.setExamDate(new java.util.Date(rs.getTimestamp("exam_date").getTime()));
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("获取学生成绩失败: " + e.getMessage());
        }
        return students;
    }
}