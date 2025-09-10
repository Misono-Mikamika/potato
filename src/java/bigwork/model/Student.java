package exam_system.src.java.bigwork.model;
// 作者：龙阿紫
// 负责：Student类构建
import java.io.Serializable;
import java.util.Date;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private double score;
    private Date examDate;

    // 无参构造函数 - 确保 examDate 不为 null
    public Student() {
        this.examDate = new Date(); // 初始化 examDate
    }

    // 带参数的构造函数 - 确保 examDate 不为 null
    public Student(int id, String name, double score) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.examDate = new Date(); // 初始化 examDate
    }

    public Student(int id, String name, double score, Date examDate) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.examDate = (examDate != null) ? examDate : new Date(); // 防止 null
    }

    // Getter 和 Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public Date getExamDate() {
        return examDate;
    }

    public void setExamDate(Date examDate) {
        this.examDate = (examDate != null) ? examDate : new Date(); // 防止设置 null
    }

    @Override
    public String toString() {
        return "学号: " + id + ", 姓名: " + name + ", 成绩: " + score + ", 考试时间: " + examDate;
    }
}