package ua.duikt.classroom;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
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
    public List<CourseInfo> listCourses() {
        try {
            return service.getCourses();
        } catch (IOException e) {
            throw error(e);
        }
    }

    @McpTool(name = "list_coursework", description = "Усі завдання курсу: дедлайн (київський час), максимальний бал, статус здачі та оцінка")
    public List<TaskInfo> listCoursework(@McpToolParam(description = "id курсу з list_courses") String courseId) {
        try {
            return service.getTasks(courseId);
        } catch (IOException e) {
            throw error(e);
        }
    }

    @McpTool(name = "upcoming_deadlines", description = "Нездані завдання з усіх курсів, у яких дедлайн у найближчі N днів, відсортовані за дедлайном")
    public List<TaskInfo> upcomingDeadlines(@McpToolParam(description = "кількість днів, за замовчуванням 7", required = false) Integer days) {
        try {
            return service.getUpcomingDeadlines(days == null ? 7 : days);
        } catch (IOException e) {
            throw error(e);
        }
    }

    @McpTool(name = "list_announcements", description = "Останні 10 оголошень курсу")
    public List<AnnouncementInfo> listAnnouncements(@McpToolParam(description = "id курсу з list_courses") String courseId) {
        try {
            return service.getAnnouncements(courseId);
        } catch (IOException e) {
            throw error(e);
        }
    }

    private RuntimeException error(IOException e) {
        if (e instanceof GoogleJsonResponseException g && g.getDetails() != null) {
            return new RuntimeException("Помилка Google Classroom API: " + g.getDetails().getMessage());
        }
        return new RuntimeException("Помилка з'єднання з Google Classroom: " + e.getMessage());
    }
}
