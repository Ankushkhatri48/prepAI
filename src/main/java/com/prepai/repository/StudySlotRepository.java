package com.prepai.repository;

import com.prepai.entity.StudySlot;
import com.prepai.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface StudySlotRepository extends JpaRepository<StudySlot, Long> {
    List<StudySlot> findByUserIdOrderByDateAscStartTimeAsc(Long userId);
    List<StudySlot> findByUserIdAndDateOrderByStartTimeAsc(Long userId, LocalDate date);
    List<StudySlot> findByDateBeforeAndStatus(LocalDate date, TaskStatus status);
    void deleteByUserIdAndDateGreaterThanEqualAndStatus(Long userId, LocalDate date, TaskStatus status);
}
