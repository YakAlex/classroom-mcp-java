package ua.duikt.classroom.dto;

import java.time.LocalDateTime;

public record TaskInfo(String course, String courseId, String id, String title,
                       LocalDateTime deadline, Double maxPoints, String status, Double grade) {
}
