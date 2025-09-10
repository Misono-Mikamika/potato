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