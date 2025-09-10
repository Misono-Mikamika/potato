import exam_system.src.java.bigwork.client.StudentClient;
import exam_system.src.java.bigwork.server.TeacherServer;

public class main {
    public static void main(String[] args) {
       // if (args.length > 0 && "teacher".equals(args[0])) {
            TeacherServer.main(new String[]{});
       // } else {
            StudentClient.main(new String[]{});
      //  }
    }
}