package com.prepai.repository;

import com.prepai.entity.TaskStatus;
import com.prepai.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findBySubjectIdOrderByOrderIndexAsc(Long subjectId);
    List<Topic> findBySubjectUserIdOrderBySubjectIdAscOrderIndexAsc(Long userId);
    Optional<Topic> findFirstBySubjectIdAndOrderIndexGreaterThanOrderByOrderIndexAsc(Long subjectId, int orderIndex);
    long countBySubjectIdAndStatus(Long subjectId, TaskStatus status);
    long countBySubjectId(Long subjectId);
}
