package ua.duikt.classroom;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import ua.duikt.classroom.dto.AnnouncementInfo;
import ua.duikt.classroom.dto.CourseInfo;
import ua.duikt.classroom.dto.TaskInfo;

import java.io.IOException;
import java.util.List;

@Component
public class ClassroomTools {

    private final ClassroomService service;

    public ClassroomTools(ClassroomService service) {
        this.service = service;
    }

    @McpTool(name = "list_courses", description = "Список активних курсів Google Classroom: id, назва, секція, посилання")
    public List<CourseInfo> listCourses() throws IOException {
        return service.getCourses();
    }

    @McpTool(name = "list_coursework", description = "Усі завдання курсу: дедлайн (київський час), максимальний бал, статус здачі та оцінка")
    public List<TaskInfo> listCoursework(@McpToolParam(description = "id курсу з list_courses") String courseId) throws IOException {
        return service.getTasks(courseId);
    }

    @McpTool(name = "list_announcements", description = "Останні 10 оголошень курсу")
    public List<AnnouncementInfo> listAnnouncements(@McpToolParam(description = "id курсу з list_courses") String courseId) throws IOException {
        return service.getAnnouncements(courseId);
    }
}
