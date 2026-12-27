package com.prepai.service;

import com.prepai.dto.SubjectDto;
import com.prepai.dto.SubjectRequest;
import com.prepai.entity.*;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.PracticeTaskRepository;
import com.prepai.repository.SubjectRepository;
import com.prepai.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final PracticeTaskRepository practiceTaskRepository;

    public List<SubjectDto> getUserSubjects(Long userId) {
        return subjectRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public SubjectDto createSubject(User user, SubjectRequest request) {
        int weight = request.getWeightPercent() != null ? request.getWeightPercent() : defaultWeight(request.getPriority());
        Subject subject = Subject.builder()
                .user(user)
                .name(request.getName())
                .priority(request.getPriority())
                .weightPercent(weight)
                .build();
        return toDto(subjectRepository.save(subject));
    }

    @Transactional
    public void seedDefaultRoadmap(User user) {
        if (!subjectRepository.findByUserId(user.getId()).isEmpty()) {
            return;
        }

        Subject dsa = subjectRepository.save(Subject.builder()
                .user(user).name("Data Structures & Algorithms").priority(Priority.HIGH).weightPercent(45).build());
        Subject javaBackend = subjectRepository.save(Subject.builder()
                .user(user).name("Java & Spring Boot").priority(Priority.HIGH).weightPercent(35).build());
        Subject sql = subjectRepository.save(Subject.builder()
                .user(user).name("SQL & Database Design").priority(Priority.MEDIUM).weightPercent(20).build());

        Topic t1 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Arrays & Hashing").description("Two pointers, prefix sums, hash maps").orderIndex(1).estimatedMinutes(90).status(TaskStatus.PENDING).build());
        Topic t2 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Sliding Window & Two Pointers").description("Fixed and variable window patterns").orderIndex(2).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic t3 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Trees & Graphs").description("BFS, DFS, shortest paths, topological sort").orderIndex(3).estimatedMinutes(120).status(TaskStatus.LOCKED).build());

        Topic j1 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Java 21 & Collections").description("Streams, Records, Virtual Threads, HashMap internals").orderIndex(1).estimatedMinutes(90).status(TaskStatus.PENDING).build());
        Topic j2 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Spring Boot & REST APIs").description("IoC, DI, JPA, Validation, Exception Handling").orderIndex(2).estimatedMinutes(120).status(TaskStatus.LOCKED).build());

        Topic s1 = topicRepository.save(Topic.builder()
                .subject(sql).title("Joins, Aggregations & Window Functions").description("INNER/LEFT JOIN, GROUP BY, RANK, ROW_NUMBER").orderIndex(1).estimatedMinutes(60).status(TaskStatus.PENDING).build());

        seedTasks(t1, Platform.LEETCODE,
                "Two Sum", "https://leetcode.com/problems/two-sum/",
                "Group Anagrams", "https://leetcode.com/problems/group-anagrams/",
                "Longest Consecutive Sequence", "https://leetcode.com/problems/longest-consecutive-sequence/");
        seedTasks(t2, Platform.LEETCODE,
                "Best Time to Buy and Sell Stock", "https://leetcode.com/problems/best-time-to-buy-and-sell-stock/",
                "Longest Substring Without Repeating Characters", "https://leetcode.com/problems/longest-substring-without-repeating-characters/",
                "Minimum Window Substring", "https://leetcode.com/problems/minimum-window-substring/");
        seedTasks(t3, Platform.LEETCODE,
                "Invert Binary Tree", "https://leetcode.com/problems/invert-binary-tree/",
                "Number of Islands", "https://leetcode.com/problems/number-of-islands/",
                "Word Ladder", "https://leetcode.com/problems/word-ladder/");

        seedTasks(j1, Platform.BACKEND,
                "Implement LRU Cache in Java", "https://leetcode.com/problems/lru-cache/",
                "Thread-Safe Producer Consumer", "https://docs.oracle.com/javase/tutorial/essential/concurrency/",
                "Custom Concurrent Rate Limiter", "https://refactoring.guru/design-patterns");
        seedTasks(j2, Platform.BACKEND,
                "Build CRUD REST API with Validation", "https://spring.io/guides/gs/rest-service/",
                "Implement JWT Stateless Auth Filter", "https://spring.io/guides/topicals/spring-security-architecture/",
                "Design Idempotent Payment Webhook", "https://spring.io/projects/spring-boot");

        seedTasks(s1, Platform.SQL,
                "Combine Two Tables", "https://leetcode.com/problems/combine-two-tables/",
                "Second Highest Salary", "https://leetcode.com/problems/second-highest-salary/",
                "Department Top Three Salaries", "https://leetcode.com/problems/department-top-three-salaries/");
    }

    private void seedTasks(Topic topic, Platform platform,
                           String easyTitle, String easyUrl,
                           String medTitle, String medUrl,
                           String hardTitle, String hardUrl) {
        practiceTaskRepository.saveAll(List.of(
                PracticeTask.builder().topic(topic).title(easyTitle).platform(platform).difficulty(Difficulty.EASY).url(easyUrl).unlocked(false).isCompleted(false).build(),
                PracticeTask.builder().topic(topic).title(medTitle).platform(platform).difficulty(Difficulty.MEDIUM).url(medUrl).unlocked(false).isCompleted(false).build(),
                PracticeTask.builder().topic(topic).title(hardTitle).platform(platform).difficulty(Difficulty.HARD).url(hardUrl).unlocked(false).isCompleted(false).build()
        ));
    }

    public Subject getOwnedSubject(Long subjectId, Long userId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        if (!subject.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Subject not found");
        }
        return subject;
    }

    private int defaultWeight(Priority priority) {
        return switch (priority) {
            case HIGH -> 50;
            case MEDIUM -> 30;
            case LOW -> 20;
        };
    }

    private SubjectDto toDto(Subject subject) {
        long total = topicRepository.countBySubjectId(subject.getId());
        long done = topicRepository.countBySubjectIdAndStatus(subject.getId(), TaskStatus.DONE);
        double pct = total == 0 ? 0.0 : Math.round((done * 100.0 / total) * 10.0) / 10.0;
        return SubjectDto.builder()
                .id(subject.getId())
                .name(subject.getName())
                .priority(subject.getPriority())
                .weightPercent(subject.getWeightPercent())
                .completionPercent(pct)
                .build();
    }
}
