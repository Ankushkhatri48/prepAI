package com.prepai.service;

import com.prepai.dto.AdminGlobalStatsDto;
import com.prepai.dto.AdminUserStatsDto;
import com.prepai.entity.Role;
import com.prepai.entity.Subject;
import com.prepai.entity.TaskStatus;
import com.prepai.entity.Topic;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.ActivityLogRepository;
import com.prepai.repository.PracticeTaskRepository;
import com.prepai.repository.StudySlotRepository;
import com.prepai.repository.SubjectRepository;
import com.prepai.repository.TopicRepository;
import com.prepai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final PracticeTaskRepository practiceTaskRepository;
    private final StudySlotRepository studySlotRepository;
    private final ActivityLogRepository activityLogRepository;

    public List<AdminUserStatsDto> getAllUserStats() {
        return userRepository.findAll().stream()
                .map(user -> {
                    Map<String, Double> completion = new LinkedHashMap<>();
                    for (Subject sub : subjectRepository.findByUserId(user.getId())) {
                        long total = topicRepository.countBySubjectId(sub.getId());
                        long done = topicRepository.countBySubjectIdAndStatus(sub.getId(), TaskStatus.DONE);
                        double pct = total == 0 ? 0.0 : Math.round((done * 100.0 / total) * 10.0) / 10.0;
                        completion.put(sub.getName(), pct);
                    }
                    return AdminUserStatsDto.builder()
                            .id(user.getId())
                            .name(user.getName())
                            .email(user.getEmail())
                            .role(user.getRole().name())
                            .enabled(user.isEnabled())
                            .dailyHours(user.getDailyHours())
                            .lastActiveAt(user.getLastActiveAt())
                            .subjectCompletionPercent(completion)
                            .build();
                })
                .toList();
    }

    @Transactional
    public AdminUserStatsDto toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        return AdminUserStatsDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .dailyHours(user.getDailyHours())
                .lastActiveAt(user.getLastActiveAt())
                .subjectCompletionPercent(Map.of())
                .build();
    }

    @Transactional
    public void deleteUser(Long userId, String currentAdminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException("Admin cannot delete their own account");
        }
        studySlotRepository.deleteAll(studySlotRepository.findByUserIdOrderByDateAscStartTimeAsc(userId));
        practiceTaskRepository.deleteAll(practiceTaskRepository.findByTopicSubjectUserId(userId));
        List<Subject> subjects = subjectRepository.findByUserId(userId);
        for (Subject subject : subjects) {
            List<Topic> topics = topicRepository.findBySubjectIdOrderByOrderIndexAsc(subject.getId());
            topicRepository.deleteAll(topics);
        }
        subjectRepository.deleteAll(subjects);
        activityLogRepository.deleteAll(activityLogRepository.findAll().stream()
                .filter(l -> l.getUser().getId().equals(userId))
                .toList());
        userRepository.delete(user);
    }

    @Transactional
    public AdminUserStatsDto toggleUserRole(Long userId, String currentAdminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException("Admin cannot change their own role");
        }
        user.setRole(user.getRole() == Role.ROLE_ADMIN ? Role.ROLE_USER : Role.ROLE_ADMIN);
        userRepository.save(user);
        return AdminUserStatsDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .dailyHours(user.getDailyHours())
                .lastActiveAt(user.getLastActiveAt())
                .subjectCompletionPercent(Map.of())
                .build();
    }

    public AdminGlobalStatsDto getGlobalStats() {
        long totalUsers = userRepository.count();
        long active7Days = userRepository.countByLastActiveAtAfter(LocalDateTime.now().minusDays(7));
        long aiRoadmaps = activityLogRepository.countByAction("AI_ROADMAP_GENERATED");
        return AdminGlobalStatsDto.builder()
                .totalUsers(totalUsers)
                .activeUsersLast7Days(active7Days)
                .totalAiRoadmapsGenerated(aiRoadmaps)
                .build();
    }
}
