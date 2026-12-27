package com.prepai.service;

import com.prepai.dto.ActivityLogDto;
import com.prepai.entity.ActivityLog;
import com.prepai.entity.User;
import com.prepai.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public void log(User user, String action, String details) {
        ActivityLog log = ActivityLog.builder()
                .user(user)
                .action(action)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
        activityLogRepository.save(log);
    }

    public List<ActivityLogDto> getRecentLogs() {
        return activityLogRepository.findTop50ByOrderByTimestampDesc().stream()
                .map(l -> ActivityLogDto.builder()
                        .id(l.getId())
                        .userEmail(l.getUser().getEmail())
                        .userName(l.getUser().getName())
                        .action(l.getAction())
                        .details(l.getDetails())
                        .timestamp(l.getTimestamp())
                        .build())
                .toList();
    }
}
