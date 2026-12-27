package com.prepai.controller;

import com.prepai.dto.PracticeTaskDto;
import com.prepai.dto.SubjectDto;
import com.prepai.dto.SubjectRequest;
import com.prepai.dto.TopicDto;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.UserRepository;
import com.prepai.service.SubjectService;
import com.prepai.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final SubjectService subjectService;
    private final TopicService topicService;

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole().name(),
                "dailyHours", user.getDailyHours()
        ));
    }

    @PutMapping("/daily-hours")
    public ResponseEntity<Map<String, Object>> updateDailyHours(Authentication auth, @RequestBody Map<String, Double> body) {
        User user = getCurrentUser(auth);
        double hours = body.getOrDefault("dailyHours", 4.0);
        user.setDailyHours(Math.max(1.0, Math.min(16.0, hours)));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("dailyHours", user.getDailyHours()));
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectDto>> getSubjects(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(subjectService.getUserSubjects(user.getId()));
    }

    @PostMapping("/subjects")
    public ResponseEntity<SubjectDto> createSubject(Authentication auth, @Valid @RequestBody SubjectRequest request) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(subjectService.createSubject(user, request));
    }

    @DeleteMapping("/subjects/{subjectId}")
    public ResponseEntity<Void> deleteSubject(Authentication auth, @PathVariable Long subjectId) {
        User user = getCurrentUser(auth);
        subjectService.deleteSubject(user, subjectId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/seed-default")
    public ResponseEntity<List<SubjectDto>> seedDefault(Authentication auth) {
        User user = getCurrentUser(auth);
        subjectService.seedDefaultRoadmap(user);
        return ResponseEntity.ok(subjectService.getUserSubjects(user.getId()));
    }

    @GetMapping("/topics")
    public ResponseEntity<List<TopicDto>> getTopics(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(topicService.getUserTopics(user.getId()));
    }

    @PostMapping("/topics/{topicId}/complete")
    public ResponseEntity<TopicDto> completeTopic(Authentication auth, @PathVariable Long topicId) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(topicService.markTopicDone(user, topicId));
    }

    @PostMapping("/tasks/{taskId}/toggle")
    public ResponseEntity<PracticeTaskDto> toggleTask(Authentication auth, @PathVariable Long taskId) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(topicService.togglePracticeTask(user, taskId));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
