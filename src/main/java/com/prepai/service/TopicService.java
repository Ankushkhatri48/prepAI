package com.prepai.service;

import com.prepai.dto.PracticeTaskDto;
import com.prepai.dto.TopicDto;
import com.prepai.entity.PracticeTask;
import com.prepai.entity.TaskStatus;
import com.prepai.entity.Topic;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.PracticeTaskRepository;
import com.prepai.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final PracticeTaskRepository practiceTaskRepository;
    private final ActivityLogService activityLogService;

    public List<TopicDto> getUserTopics(Long userId) {
        return topicRepository.findBySubjectUserIdOrderBySubjectIdAscOrderIndexAsc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TopicDto markTopicDone(User user, Long topicId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
        if (!topic.getSubject().getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Topic not found");
        }

        topic.setStatus(TaskStatus.DONE);
        topicRepository.save(topic);

        List<PracticeTask> tasks = practiceTaskRepository.findByTopicId(topic.getId());
        for (PracticeTask task : tasks) {
            task.setUnlocked(true);
        }
        practiceTaskRepository.saveAll(tasks);

        topicRepository.findFirstBySubjectIdAndOrderIndexGreaterThanOrderByOrderIndexAsc(
                topic.getSubject().getId(), topic.getOrderIndex())
                .ifPresent(next -> {
                    if (next.getStatus() == TaskStatus.LOCKED) {
                        next.setStatus(TaskStatus.PENDING);
                        topicRepository.save(next);
                    }
                });

        activityLogService.log(user, "TOPIC_COMPLETED", "Completed topic: " + topic.getTitle());
        return toDto(topic);
    }

    @Transactional
    public PracticeTaskDto togglePracticeTask(User user, Long taskId) {
        PracticeTask task = practiceTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Practice task not found"));
        if (!task.getTopic().getSubject().getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Practice task not found");
        }
        if (!task.isUnlocked()) {
            throw new IllegalArgumentException("Complete the parent topic first to unlock this task");
        }
        task.setCompleted(!task.isCompleted());
        practiceTaskRepository.save(task);
        if (task.isCompleted()) {
            activityLogService.log(user, "TASK_COMPLETED", "Solved " + task.getDifficulty() + " task: " + task.getTitle());
        }
        return toTaskDto(task);
    }

    private TopicDto toDto(Topic topic) {
        List<PracticeTaskDto> tasks = practiceTaskRepository.findByTopicId(topic.getId())
                .stream()
                .map(this::toTaskDto)
                .toList();
        return TopicDto.builder()
                .id(topic.getId())
                .subjectId(topic.getSubject().getId())
                .subjectName(topic.getSubject().getName())
                .title(topic.getTitle())
                .description(topic.getDescription())
                .orderIndex(topic.getOrderIndex())
                .estimatedMinutes(topic.getEstimatedMinutes())
                .status(topic.getStatus())
                .practiceTasks(tasks)
                .build();
    }

    private PracticeTaskDto toTaskDto(PracticeTask task) {
        return PracticeTaskDto.builder()
                .id(task.getId())
                .topicId(task.getTopic().getId())
                .title(task.getTitle())
                .platform(task.getPlatform())
                .difficulty(task.getDifficulty())
                .url(task.getUrl())
                .isCompleted(task.isCompleted())
                .unlocked(task.isUnlocked())
                .build();
    }
}
