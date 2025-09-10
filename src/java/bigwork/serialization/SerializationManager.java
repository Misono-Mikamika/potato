package exam_system.src.java.bigwork.serialization;
// 作者：王晨妹
// 负责：序列化模块

import exam_system.src.java.bigwork.model.Student;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class SerializationManager {
    // 定义resources目录路径
    private static final String RESOURCES_DIR = "src/resources/";

    // 确保resources目录存在
    static {
        File resourcesDir = new File(RESOURCES_DIR);
        if (!resourcesDir.exists()) {
            resourcesDir.mkdirs();
        }
    }

    public static boolean serializeStudent(Student student, String filename) {
        // 将文件存储在resources目录下
        String filePath = RESOURCES_DIR + filename;
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filePath))) {
            oos.writeObject(student);
            return true;
        } catch (IOException e) {
            System.err.println("序列化失败: " + e.getMessage());
            return false;
        }
    }

    public static Student deserializeStudent(String filename) {
        // 从resources目录读取文件
        String filePath = RESOURCES_DIR + filename;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filePath))) {
            return (Student) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("反序列化失败: " + e.getMessage());
            return null;
        }
    }

    public static List<Student> getAllSerializedStudents() {
        List<Student> students = new ArrayList<>();
        File dir = new File(RESOURCES_DIR);

        if (dir.exists() && dir.isDirectory()) {
            // 查找所有以"student_"开头、".dat"结尾的文件
            File[] files = dir.listFiles((d, name) ->
                    name.startsWith("student_") && name.endsWith(".dat"));

            if (files != null) {
                for (File file : files) {
                    try {
                        Student student = deserializeStudent(file.getName());
                        if (student != null) {
                            students.add(student);
                        }
                    } catch (Exception e) {
                        System.err.println("反序列化文件 " + file.getName() + " 失败: " + e.getMessage());
                    }
                }
            }
        }
        return students;
    }
}