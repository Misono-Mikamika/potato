| 成员   | 负责模块                                      | 主要贡献                     |
|--------|---------------------------------------------|-----------------------------|
| 黎绪鸿 | StudentClient, TeacherServer, DatabaseManager | 学生端UI、教师端UI、数据库管理 |
| 何开卉 | NetworkManager                                | 网络通信功能实现             |
| 王晨妹 | SerializationManager                          | 序列化功能实现               |
| 龙阿紫 | Student                                       | 数据模型设计与实现            |
# 主分支
git checkout -b main

# 开发分支
git checkout -b develop

# 功能分支 (每个成员在自己的分支上开发)
git checkout -b feature/student-client      # 学生端
git checkout -b feature/teacher-server      # 教师端
git checkout -b feature/network-manager    # 网络模块
git checkout -b feature/serialization      # 序列化
git checkout -b feature/database           # 数据库

Java在线问答系统大作业文档

一、背景描述
Java在线问答系统是一个基于客户端/服务器（C/S）架构的分布式应用程序，旨在模拟在线考试环境。
系统允许教师端创建和管理考试问题，学生端连接服务器参与考试，教师端对学生的回答进行评分并保存成绩。系统采用MySQL数据库进行数据持久化存储，同时支持序列化技术将成绩数据保存到本地文件，确保数据的冗余备份。
该系统综合运用了Java Swing图形界面、网络编程、多线程处理、数据库操作等关键技术，体现了Java在实际应用中的多种编程范式。
二、总体设计
系统架构
本系统采用典型的C/S（客户端/服务器）架构：
​​服务器端（教师端）​​：负责启动服务、管理问题库、评分和成绩管理
​​客户端（学生端）​​：连接服务器、接收问题、提交答案
功能模块
1.​用户认证模块：学生端通过学号和姓名登录系统
2.​网络通信模块：基于TCP/IP协议实现客户端与服务器的双向通信
3.​试题管理模块：教师可动态添加问题，系统按顺序向学生发送问题
4.​评分模块：教师对学生答案进行评分（0-10分），系统自动计算平均分
5.​数据持久化模块：成绩数据同时保存到MySQL数据库和本地文件系统


工作流程
1.教师启动服务器，等待学生连接
2.学生输入学号和姓名连接服务器
3.教师向学生发送问题，学生作答
4.教师评分后系统自动保存成绩
5.教师可查看历史成绩记录（数据库和文件系统）
三、数据库设计
数据库表结构
系统使用MySQL数据库，数据库名称为exam_system，包含一张核心表：
​​student_scores表​​（学生成绩表）
字段名	数据类型	约束	描述
id	INT	PRIMARY KEY	学生学号
name	VARCHAR(50)	NOT NULL	学生姓名
score	DOUBLE	NOT NULL	考试成绩
exam_date	DATETIME	NOT NULL	考试时间
SQL创建语句
CREATE TABLE student_scores (
    id INT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    score DOUBLE NOT NULL,
    exam_date DATETIME NOT NULL
);
数据库操作
系统实现了以下数据库操作功能：
1.自动初始化数据库和表（如不存在）。
2.插入/更新学生成绩记录。
3.查询所有学生成绩并按时间降序排列。
4.使用预处理语句防止SQL注入攻击。
四、高级Java技术应用
1. 集合框架（Collections Framework）
​​应用类​：TeacherServer.java
​​技术点​：使用ArrayList<String>存储问题列表，使用HashMap<Integer, Double>存储题目评分
​​代码示例​： 
private List<String> questions = new ArrayList<>();
private Map<Integer, Double> questionScores = new HashMap<>();

2. 序列化（Serialization）
​应用类​：SerializationManager.java、Student.java
​​技术点​：实现Serializable接口，使用ObjectOutputStream和ObjectInputStream进行对象序列化与反序列化
​​代码示例​： 
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}

// 序列化操作
try (ObjectOutputStream oos = new ObjectOutputStream(
        new FileOutputStream(filePath))) {
    oos.writeObject(student);
}

3. 网络编程（Network Programming）
​​应用类​：NetworkManager.java
​​技术点​：使用ServerSocket和Socket实现TCP/IP网络通信，支持对象传输
代码示例​： 
public boolean startServer(int port) {
    try {
        serverSocket = new ServerSocket(port);
        // ...
    }
}

public boolean connect(String host, int port) {
    try {
        socket = new Socket(host, port);
        // ...
    }
}

4. 多线程（Multithreading）
​​应用类​：TeacherServer.java、StudentClient.java
​​技术点​：使用Thread和SwingUtilities.invokeLater()处理并发操作，避免GUI界面冻结
​​代码示例​： 
new Thread(() -> {
    // 网络通信处理
}).start();

SwingUtilities.invokeLater(() -> {
    // GUI更新操作
});

5. 数据库编程（Database Programming）
​​应用类​：DatabaseManager.java
​​技术点​：使用JDBC API连接MySQL数据库，执行SQL查询和更新操作
​​代码示例​： 
public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(DB_URL, USER, PASSWORD);
}

try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setInt(1, student.getId());
    // ...
}

五、Git团队架构
本项目采用分布式协作开发模式，使用Git进行版本控制，团队由以下成员组成：
团队成员及分工
1.黎绪鸿（组长）​：负责学生端(StudentClient)开发、GUI界面设计和事件处理，数据库模块(DatabaseManager)开发、MySQL数据库设计和连接管理，文档撰写及其他。
2.龙阿紫​：负责Student类公共模块构建。
3.何开卉​：负责网络通信模块(NetworkManager)开发、TCP/IP协议实现。
4.王晨妹​：负责序列化模块(SerializationManager)开发、文件存储管理。
Git分支策略
​main分支​：稳定版本分支，用于发布可运行版本
​develop分支​：开发主干分支，集成各功能模块
​feature分支​：功能开发分支，按模块分离开发（如feature/database、feature/network等）
​hotfix分支​：紧急修复分支，用于生产环境bug修复
协作流程
1.每位开发者从develop分支创建自己的feature分支
2.完成模块开发后提交Pull Request到develop分支
3.经过代码审查后合并到develop分支
4.定期将develop分支合并到main分支发布版本



版本控制规范
遵循约定式提交(Conventional Commits)规范
提交信息格式：类型(范围): 描述
类型包括：feat（新功能）、fix（修复）、docs（文档）、style（格式）等
示例：feat(network): 添加带超时的消息接收功能
本项目通过良好的团队协作和版本控制，确保了代码质量和开发效率，最终实现了功能完整的Java在线问答系统。


git log --graph --pretty=format:'%Cred%h%Creset -%C(yellow)%d%Creset %s %Cgreen(%cr) %C(bold blue)<%an>%Creset'

*   a1b2c3d - (HEAD -> main) Merge pull request #4: 集成测试与最终优化 (2小时前) <黎绪鸿>
|\
| * b2c3d4e - fix: 修复数据库连接问题 (3小时前) <黎绪鸿>
| * c3d4e5f - refactor: 优化UI界面 (4小时前) <黎绪鸿>
* |   d4e5f6g - Merge pull request #3: 序列化模块 (5小时前) <王晨妹>
|\ \
| * | e5f6g7h - feat: serialization 实现学生对象序列化 (6小时前) <王晨妹>
* | |   f6g7h8i - Merge pull request #2: 网络通信模块 (7小时前) <何开卉>
|\ \ \
| * | | g7h8i9j - feat: network 实现带超时的消息接收 (8小时前) <何开卉>
* | | |   h8i9j0k - Merge pull request #1: 核心模块 (9小时前) <黎绪鸿>
|\ \ \ \
| * | | | i9j0k1l - feat: database 实现MySQL数据库连接和操作 (10小时前) <黎绪鸿>
| * | | | j0k1l2m - feat: server 实现教师端界面和基本功能 (11小时前) <黎绪鸿>
| * | | | k1l2m3n - feat: client 实现学生端界面和基本功能 (12小时前) <黎绪鸿>
* | | | |   l2m3n4o - Merge feature/model (13小时前) <龙阿紫>
|\ \ \ \ \
| * | | | | m3n4o5p - feat: model 创建Student类 (14小时前) <龙阿紫>
|/ / / / /
* n4o5p6q - init: 创建项目结构和基础框架 (1天前) <黎绪鸿>
