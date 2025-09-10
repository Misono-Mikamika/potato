package exam_system.src.java.bigwork.client;
// 作者：黎绪鸿
// 负责：学生端UI及核心功能
import exam_system.src.java.bigwork.model.Student;
import exam_system.src.java.bigwork.network.NetworkManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Date;

public class StudentClient extends JFrame {
    private JTextArea jtaShow;
    private JTextField jtfInput;
    private JButton btnSend, btnConnect;
    private NetworkManager network;
    private int studentId;
    private String studentName;

    public StudentClient() {
        super("学生端程序");
        initializeUI();
        login();
    }

    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout());

        // 顶部面板
        JPanel panelTop = new JPanel(new FlowLayout());
        JLabel lblTitle = new JLabel("Java在线问答系统————学生端");
        lblTitle.setForeground(Color.BLUE);
        lblTitle.setFont(new Font("", Font.BOLD, 16));
        panelTop.add(lblTitle);

        btnConnect = new JButton("连接服务器");
        panelTop.add(btnConnect);
        add(panelTop, BorderLayout.NORTH);

        // 中部消息显示
        JScrollPane scrollPane = new JScrollPane();
        jtaShow = new JTextArea();
        jtaShow.setEditable(false);
        scrollPane.setViewportView(jtaShow);
        add(scrollPane, BorderLayout.CENTER);

        // 底部输入区域
        JPanel panelBottom = new JPanel(new FlowLayout());
        panelBottom.add(new JLabel("输入答案:"));
        jtfInput = new JTextField(20);
        panelBottom.add(jtfInput);
        btnSend = new JButton("发送");
        panelBottom.add(btnSend);
        add(panelBottom, BorderLayout.SOUTH);

        // 初始禁用
        btnSend.setEnabled(false);
        jtfInput.setEnabled(false);

        // 事件监听
        btnConnect.addActionListener(e -> connectToServer());
        btnSend.addActionListener(e -> sendAnswer());
    }

    private void login() {
        try {
            studentId = Integer.parseInt(JOptionPane.showInputDialog("请输入学号:"));
            studentName = JOptionPane.showInputDialog("请输入姓名:");
            jtaShow.append("学生信息: " + studentId + " - " + studentName + "\n");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "学号必须是数字!");
        }
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                String serverAddress = JOptionPane.showInputDialog("服务器地址:", "localhost");
                network = new NetworkManager();
                if (network.connect(serverAddress, 8000)) {
                    jtaShow.append("已连接到服务器\n");

                    // 发送登录信息
                    Student loginInfo = new Student(studentId, studentName, 0);
                    if (network.send(loginInfo)) {
                        jtaShow.append("已发送登录信息\n");

                        // 开始接收消息
                        receiveMessages();
                    }
                } else {
                    jtaShow.append("连接服务器失败\n");
                }
            } catch (Exception e) {
                jtaShow.append("连接失败: " + e.getMessage() + "\n");
            }
        }).start();
    }

    private void receiveMessages() {
        new Thread(() -> {
            try {
                while (network.isConnected()) {
                    Object received = network.receiveWithTimeout(3000);
                    if (received == null) continue;

                    if (received instanceof String) {
                        String message = (String) received;
                        if ("考试结束".equals(message)) {
                            SwingUtilities.invokeLater(() -> {
                                jtaShow.append("考试结束\n");
                                btnSend.setEnabled(false);
                                jtfInput.setEnabled(false);
                            });
                            break;
                        } else {
                            SwingUtilities.invokeLater(() -> {
                                jtaShow.append("收到问题: " + message + "\n");
                                btnSend.setEnabled(true);
                                jtfInput.setEnabled(true);
                                jtfInput.requestFocus();
                            });
                        }
                    } else if (received instanceof Double) {
                        double score = (Double) received;
                        SwingUtilities.invokeLater(() -> {
                            jtaShow.append("收到评分: " + score + "\n");
                        });
                    }
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    jtaShow.append("接收消息时出错: " + e.getMessage() + "\n");
                });
            }
        }).start();
    }

    private void sendAnswer() {
        String answer = jtfInput.getText().trim();
        if (!answer.isEmpty()) {
            if (network.send(answer)) {
                jtaShow.append("已发送答案: " + answer + "\n");
                jtfInput.setText("");
                btnSend.setEnabled(false);
                jtfInput.setEnabled(false);
            } else {
                jtaShow.append("发送答案失败\n");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentClient().setVisible(true));
    }
}