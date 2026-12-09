package ua.duikt.classroom.dto;

import java.time.LocalDateTime;

public record AnnouncementInfo(LocalDateTime date, String text) {
}
