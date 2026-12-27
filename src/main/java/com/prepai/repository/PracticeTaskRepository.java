package com.prepai.repository;

import com.prepai.entity.PracticeTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PracticeTaskRepository extends JpaRepository<PracticeTask, Long> {
    List<PracticeTask> findByTopicId(Long topicId);
    List<PracticeTask> findByTopicSubjectUserId(Long userId);
}
