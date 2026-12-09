package ua.duikt.classroom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClassroomMcpApplication {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--auth")) {
            GoogleConfig.login(".");
            System.out.println("Вхід виконано, токен збережено в папці tokens");
            return;
        }
        SpringApplication.run(ClassroomMcpApplication.class, args);
    }
}
