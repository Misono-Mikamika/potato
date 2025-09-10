package exam_system.src.java.bigwork.server;
// 作者：黎绪鸿
// 负责：教师端UI及核心功能

import exam_system.src.java.bigwork.model.Student;
import exam_system.src.java.bigwork.network.NetworkManager;
import exam_system.src.java.bigwork.database.DatabaseManager;
import exam_system.src.java.bigwork.serialization.SerializationManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.Socket;
import java.util.*;
import java.util.List;
import java.util.Date;

public class TeacherServer extends JFrame {
    private JTextArea jtaShow;
    private JTextField jtfInput, jtfScore;
    private JButton btnSend, btnStartServer, btnShowScores, btnSubmitScore;
    private NetworkManager network;
    private List<String> questions;
    private int currentQuestionIndex;
    private String currentStudentName;
    private int currentStudentId;
    private Map<Integer, Double> questionScores = new HashMap<>();

    public TeacherServer() {
        super("教师端程序");
        initializeUI();
        initializeData();
    }

    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        // 顶部面板
        JPanel panelTop = new JPanel(new FlowLayout());
        JLabel lblTitle = new JLabel("Java在线问答系统————教师端");
        lblTitle.setForeground(Color.BLUE);
        lblTitle.setFont(new Font("", Font.BOLD, 16));
        panelTop.add(lblTitle);

        btnStartServer = new JButton("启动服务器");
        btnShowScores = new JButton("查看成绩");
        panelTop.add(btnStartServer);
        panelTop.add(btnShowScores);
        add(panelTop, BorderLayout.NORTH);

        // 中部消息显示
        JScrollPane scrollPane = new JScrollPane();
        jtaShow = new JTextArea();
        jtaShow.setEditable(false);
        scrollPane.setViewportView(jtaShow);
        add(scrollPane, BorderLayout.CENTER);

        // 底部面板
        JPanel panelBottom = new JPanel(new GridLayout(1, 2));

        // 左侧：问题输入
        JPanel panelLeft = new JPanel(new FlowLayout());
        panelLeft.add(new JLabel("输入问题:"));
        jtfInput = new JTextField(20);
        panelLeft.add(jtfInput);
        btnSend = new JButton("发送问题");
        panelLeft.add(btnSend);
        panelBottom.add(panelLeft);

        // 右侧：评分
        JPanel panelRight = new JPanel(new FlowLayout());
        panelRight.add(new JLabel("评分(0-10):"));
        jtfScore = new JTextField(5);
        panelRight.add(jtfScore);
        btnSubmitScore = new JButton("提交评分");
        panelRight.add(btnSubmitScore);
        panelBottom.add(panelRight);

        add(panelBottom, BorderLayout.SOUTH);

        // 事件监听
        btnStartServer.addActionListener(e -> startServer());
        btnSend.addActionListener(e -> sendQuestion());
        btnSubmitScore.addActionListener(e -> submitScore());
        btnShowScores.addActionListener(e -> showScores());

        // 初始禁用评分相关组件
        jtfScore.setEnabled(false);
        btnSubmitScore.setEnabled(false);
    }

    private void initializeData() {
        questions = new ArrayList<>();
        questions.add("Java中的基本数据类型有哪些？");
        questions.add("解释一下面向对象编程的三大特性");
        questions.add("什么是Java中的多态？");
        currentQuestionIndex = 0;

        jtaShow.append("初始问题:\n");
        for (int i = 0; i < questions.size(); i++) {
            jtaShow.append((i + 1) + ". " + questions.get(i) + "\n");
        }
    }

    private void startServer() {
        new Thread(() -> {
            try {
                network = new NetworkManager();
                if (network.startServer(8000)) {
                    jtaShow.append("服务器启动成功，等待学生连接...\n");

                    // 使用NetworkManager接受客户端连接
                    if (network.acceptClient()) {
                        jtaShow.append("学生已连接\n");

                        // 处理学生登录
                        Object loginInfo = network.receive();
                        if (loginInfo instanceof Student) {
                            Student student = (Student) loginInfo;
                            currentStudentId = student.getId();
                            currentStudentName = student.getName();
                            jtaShow.append("学生登录: " + currentStudentName + " (学号: " + currentStudentId + ")\n");
                        }

                        // 发送欢迎消息和第一个问题
                        network.send("欢迎参加考试!");
                        network.send(questions.get(currentQuestionIndex));
                        jtaShow.append("已发送问题: " + questions.get(currentQuestionIndex) + "\n");

                        // 开始处理学生回答
                        handleStudentResponses();
                    } else {
                        jtaShow.append("接受客户端连接失败\n");
                    }
                } else {
                    jtaShow.append("服务器启动失败\n");
                }
            } catch (Exception e) {
                jtaShow.append("服务器错误: " + e.getMessage() + "\n");
            }
        }).start();
    }

    private Socket waitForClientConnection() {
        try {
            return network.getServerSocket().accept();
        } catch (IOException e) {
            jtaShow.append("等待客户端连接失败: " + e.getMessage() + "\n");
            return null;
        }
    }

    private void handleStudentResponses() {
        new Thread(() -> {
            try {
                while (network.isConnected()) {
                    Object received = network.receiveWithTimeout(3000);
                    if (received == null) continue;

                    if (received instanceof String) {
                        String answer = (String) received;
                        jtaShow.append("学生回答: " + answer + "\n");
                        jtaShow.append("请评分(0-10): ");
                        jtfScore.setEnabled(true);
                        btnSubmitScore.setEnabled(true);
                        jtfScore.requestFocus();
                    }
                }
            } catch (Exception e) {
                jtaShow.append("处理学生回答时出错: " + e.getMessage() + "\n");
            }
        }).start();
    }

    private void sendQuestion() {
        String question = jtfInput.getText().trim();
        if (!question.isEmpty()) {
            questions.add(question);
            jtaShow.append("新增问题: " + question + "\n");
            jtfInput.setText("");
        }
    }

    private void submitScore() {
        try {
            double score = Double.parseDouble(jtfScore.getText());
            if (score >= 0 && score <= 10) {
                // 保存当前评分
                questionScores.put(currentQuestionIndex, score);

                // 发送评分
                if (network.send(score)) {
                    jtaShow.append("评分已发送: " + score + "\n");

                    // 发送下一个问题或结束考试
                    currentQuestionIndex++;
                    if (currentQuestionIndex < questions.size()) {
                        if (network.send(questions.get(currentQuestionIndex))) {
                            jtaShow.append("已发送问题: " + questions.get(currentQuestionIndex) + "\n");
                        }
                    } else {
                        // 考试结束，保存成绩
                        saveStudentResult();
                        if (network.send("考试结束")) {
                            jtaShow.append("考试已结束\n");
                        }
                    }

                    jtfScore.setText("");
                    jtfScore.setEnabled(false);
                    btnSubmitScore.setEnabled(false);
                } else {
                    jtaShow.append("发送评分失败\n");
                }
            } else {
                JOptionPane.showMessageDialog(this, "请输入0-10之间的分数");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效数字");
        }
    }

    private double calculateTotalScore() {
        double sum = 0;
        for (Double score : questionScores.values()) {
            sum += score;
        }
        return sum / questionScores.size();
    }

    private void saveStudentResult() {
        // 计算总分
        double totalScore = calculateTotalScore();

        // 创建学生对象
        Student student = new Student(currentStudentId, currentStudentName, totalScore);

        // 保存到数据库
        boolean dbSuccess = DatabaseManager.saveStudent(student);

        // 序列化保存到文件
        boolean fileSuccess = SerializationManager.serializeStudent(
                student, "student_" + student.getId() + ".dat");

        jtaShow.append("成绩保存结果: " +
                (dbSuccess ? "数据库成功 " : "数据库失败 ") +
                (fileSuccess ? "文件成功" : "文件失败") + "\n");
    }
    private void showScores() {
        new Thread(() -> {
            try {
                // 清空显示区域
                SwingUtilities.invokeLater(() -> jtaShow.setText(""));

                // 从数据库获取成绩
                List<Student> dbScores = DatabaseManager.getAllStudents();

                // 从文件获取成绩 - 移除参数
                List<Student> fileScores = SerializationManager.getAllSerializedStudents();

                // 显示成绩
                SwingUtilities.invokeLater(() -> {
                    jtaShow.append("=== 数据库成绩记录 ===\n");
                    if (dbScores.isEmpty()) {
                        jtaShow.append("没有找到数据库成绩记录\n");
                    } else {
                        for (Student student : dbScores) {
                            jtaShow.append(student.toString() + "\n");
                        }
                    }

                    jtaShow.append("\n=== 文件成绩记录 ===\n");
                    if (fileScores.isEmpty()) {
                        jtaShow.append("没有找到文件成绩记录\n");
                    } else {
                        for (Student student : fileScores) {
                            jtaShow.append(student.toString() + "\n");
                        }
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    jtaShow.append("查看成绩时出错: " + e.getMessage() + "\n");
                });
            }
        }).start();
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TeacherServer().setVisible(true));
    }
}