package ua.duikt.classroom;

import com.google.api.services.classroom.Classroom;
import com.google.api.services.classroom.model.Announcement;
import com.google.api.services.classroom.model.Course;
import com.google.api.services.classroom.model.CourseWork;
import com.google.api.services.classroom.model.StudentSubmission;
import org.springframework.stereotype.Service;
import ua.duikt.classroom.dto.AnnouncementInfo;
import ua.duikt.classroom.dto.CourseInfo;
import ua.duikt.classroom.dto.TaskInfo;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClassroomService {

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");
    private static final Map<String, String> STATUSES = Map.of(
            "NEW", "не здано",
            "CREATED", "не здано",
            "TURNED_IN", "здано",
            "RETURNED", "повернуто з оцінкою",
            "RECLAIMED_BY_STUDENT", "здачу скасовано");

    private final Classroom classroom;

    public ClassroomService(Classroom classroom) {
        this.classroom = classroom;
    }

    public List<CourseInfo> getCourses() throws IOException {
        List<Course> courses = classroom.courses().list()
                .setCourseStates(List.of("ACTIVE"))
                .setPageSize(100)
                .execute()
                .getCourses();
        List<CourseInfo> result = new ArrayList<>();
        if (courses != null) {
            for (Course c : courses) {
                result.add(new CourseInfo(c.getId(), c.getName(), c.getSection(), c.getAlternateLink()));
            }
        }
        return result;
    }

    public List<TaskInfo> getTasks(String courseId) throws IOException {
        String courseName = classroom.courses().get(courseId).execute().getName();
        return getTasks(courseId, courseName);
    }

    private List<TaskInfo> getTasks(String courseId, String courseName) throws IOException {
        List<CourseWork> works = classroom.courses().courseWork().list(courseId)
                .setPageSize(100)
                .execute()
                .getCourseWork();
        List<StudentSubmission> submissions = classroom.courses().courseWork().studentSubmissions()
                .list(courseId, "-")
                .setPageSize(100)
                .execute()
                .getStudentSubmissions();

        Map<String, StudentSubmission> byWork = new HashMap<>();
        if (submissions != null) {
            for (StudentSubmission s : submissions) {
                byWork.put(s.getCourseWorkId(), s);
            }
        }

        List<TaskInfo> result = new ArrayList<>();
        if (works == null) {
            return result;
        }
        for (CourseWork w : works) {
            StudentSubmission s = byWork.get(w.getId());
            String status = s == null ? "—" : STATUSES.getOrDefault(s.getState(), s.getState());
            Double grade = s == null ? null : s.getAssignedGrade();
            result.add(new TaskInfo(courseName, courseId, w.getId(), w.getTitle(),
                    deadline(w), w.getMaxPoints(), status, grade));
        }
        return result;
    }

    public List<AnnouncementInfo> getAnnouncements(String courseId) throws IOException {
        List<Announcement> list = classroom.courses().announcements().list(courseId)
                .setPageSize(10)
                .setOrderBy("updateTime desc")
                .execute()
                .getAnnouncements();
        List<AnnouncementInfo> result = new ArrayList<>();
        if (list != null) {
            for (Announcement a : list) {
                result.add(new AnnouncementInfo(a.getUpdateTime(), a.getText()));
            }
        }
        return result;
    }

    // дедлайн у Classroom зберігається в UTC, переводимо в київський час
    private LocalDateTime deadline(CourseWork w) {
        if (w.getDueDate() == null) {
            return null;
        }
        int hours = 23;
        int minutes = 59;
        if (w.getDueTime() != null) {
            hours = w.getDueTime().getHours() == null ? 0 : w.getDueTime().getHours();
            minutes = w.getDueTime().getMinutes() == null ? 0 : w.getDueTime().getMinutes();
        }
        LocalDateTime utc = LocalDateTime.of(w.getDueDate().getYear(), w.getDueDate().getMonth(),
                w.getDueDate().getDay(), hours, minutes);
        return utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(KYIV).toLocalDateTime();
    }
}
