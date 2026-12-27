package com.prepai.service;

import com.prepai.dto.StudySlotDto;
import com.prepai.dto.StudySlotUpdateRequest;
import com.prepai.entity.*;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.StudySlotRepository;
import com.prepai.repository.SubjectRepository;
import com.prepai.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TimetableService {

    private final StudySlotRepository studySlotRepository;
    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final ActivityLogService activityLogService;

    public List<StudySlotDto> getUserTimetable(Long userId) {
        return studySlotRepository.findByUserIdOrderByDateAscStartTimeAsc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<StudySlotDto> generateTimetable(User user) {
        return generateTimetable(user, 0, null);
    }

    @Transactional
    public List<StudySlotDto> generateTimetable(User user, int totalDays) {
        return generateTimetable(user, totalDays, null);
    }

    @Transactional
    public List<StudySlotDto> generateTimetable(User user, int totalDays, String preferredStartTime) {
        LocalDate today = LocalDate.now();
        studySlotRepository.deleteByUserIdAndDateGreaterThanEqualAndStatus(user.getId(), today, TaskStatus.PENDING);

        List<Subject> subjects = subjectRepository.findByUserId(user.getId());
        if (subjects.isEmpty()) {
            return List.of();
        }

        subjects.sort(Comparator.comparingInt(s -> priorityRank(s.getPriority())));

        List<Queue<Topic>> subjectQueues = new ArrayList<>();
        for (Subject subject : subjects) {
            Queue<Topic> queue = new ArrayDeque<>();
            for (Topic t : topicRepository.findBySubjectIdOrderByOrderIndexAsc(subject.getId())) {
                if (t.getStatus() != TaskStatus.DONE) {
                    queue.add(t);
                }
            }
            if (!queue.isEmpty()) {
                subjectQueues.add(queue);
            }
        }

        List<Topic> pendingTopics = new ArrayList<>();
        boolean added;
        do {
            added = false;
            for (Queue<Topic> queue : subjectQueues) {
                if (!queue.isEmpty()) {
                    pendingTopics.add(queue.poll());
                    added = true;
                }
            }
        } while (added);

        LocalTime baseStartTime = LocalTime.of(9, 0);
        if (preferredStartTime != null && !preferredStartTime.isBlank()) {
            try {
                baseStartTime = LocalTime.parse(preferredStartTime);
            } catch (Exception ignored) {
            }
        }

        int dailyMinutes = (int) Math.max(60, Math.round(user.getDailyHours() * 60));
        LocalDate currentDate = today;
        LocalTime cursorTime = baseStartTime;
        int usedMinutesToday = 0;

        int dayStep = (totalDays > 0 && pendingTopics.size() > 1 && totalDays > pendingTopics.size())
                ? Math.max(1, totalDays / pendingTopics.size())
                : 0;

        List<StudySlot> created = new ArrayList<>();
        for (int i = 0; i < pendingTopics.size(); i++) {
            Topic topic = pendingTopics.get(i);
            int duration = Math.min(topic.getEstimatedMinutes(), dailyMinutes);
            if (dayStep > 0) {
                currentDate = today.plusDays((long) i * dayStep);
                cursorTime = baseStartTime;
            } else if (usedMinutesToday + duration > dailyMinutes) {
                currentDate = currentDate.plusDays(1);
                cursorTime = baseStartTime;
                usedMinutesToday = 0;
            }
            LocalTime endTime = cursorTime.plusMinutes(duration);
            StudySlot slot = StudySlot.builder()
                    .user(user)
                    .topic(topic)
                    .date(currentDate)
                    .startTime(cursorTime)
                    .endTime(endTime)
                    .status(TaskStatus.PENDING)
                    .build();
            created.add(studySlotRepository.save(slot));
            cursorTime = endTime.plusMinutes(15);
            usedMinutesToday += duration;
        }

        activityLogService.log(user, "TIMETABLE_GENERATED", "Generated " + created.size() + " study slots");
        return created.stream().map(this::toDto).toList();
    }

    @Transactional
    public StudySlotDto updateSlot(User user, Long slotId, StudySlotUpdateRequest request) {
        StudySlot slot = studySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Study slot not found"));
        if (!slot.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Study slot not found");
        }

        if (request.getDate() != null) {
            slot.setDate(request.getDate());
        }
        if (request.getStartTime() != null) {
            slot.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            slot.setEndTime(request.getEndTime());
        }
        if (request.getTopicId() != null) {
            Topic topic = topicRepository.findById(request.getTopicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
            slot.setTopic(topic);
        }
        if (request.getStatus() != null) {
            slot.setStatus(request.getStatus());
            if (request.getStatus() == TaskStatus.SKIPPED) {
                rescheduleToNextAvailableSlot(slot);
            }
        }

        return toDto(studySlotRepository.save(slot));
    }

    private void rescheduleToNextAvailableSlot(StudySlot skippedSlot) {
        LocalDate nextDate = skippedSlot.getDate().plusDays(1);
        List<StudySlot> existingOnNext = studySlotRepository.findByUserIdAndDateOrderByStartTimeAsc(
                skippedSlot.getUser().getId(), nextDate);
        LocalTime start = existingOnNext.isEmpty()
                ? LocalTime.of(9, 0)
                : existingOnNext.get(existingOnNext.size() - 1).getEndTime().plusMinutes(15);
        int minutes = Math.max(30, skippedSlot.getTopic().getEstimatedMinutes());
        StudySlot rescheduled = StudySlot.builder()
                .user(skippedSlot.getUser())
                .topic(skippedSlot.getTopic())
                .date(nextDate)
                .startTime(start)
                .endTime(start.plusMinutes(minutes))
                .status(TaskStatus.PENDING)
                .build();
        studySlotRepository.save(rescheduled);
    }

    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public void rolloverMissedSlots() {
        LocalDate today = LocalDate.now();
        List<StudySlot> missed = studySlotRepository.findByDateBeforeAndStatus(today, TaskStatus.PENDING);
        for (StudySlot slot : missed) {
            slot.setStatus(TaskStatus.SKIPPED);
            studySlotRepository.save(slot);
            rescheduleToNextAvailableSlot(slot);
        }
    }

    private int priorityRank(Priority priority) {
        return switch (priority) {
            case HIGH -> 1;
            case MEDIUM -> 2;
            case LOW -> 3;
        };
    }

    private StudySlotDto toDto(StudySlot slot) {
        return StudySlotDto.builder()
                .id(slot.getId())
                .topicId(slot.getTopic().getId())
                .topicTitle(slot.getTopic().getTitle())
                .subjectName(slot.getTopic().getSubject().getName())
                .priority(slot.getTopic().getSubject().getPriority())
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .status(slot.getStatus())
                .build();
    }
}
