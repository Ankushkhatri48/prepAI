package com.prepai.service;

import com.prepai.dto.SubjectDto;
import com.prepai.dto.SubjectRequest;
import com.prepai.entity.*;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.PracticeTaskRepository;
import com.prepai.repository.StudySlotRepository;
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
    private final StudySlotRepository studySlotRepository;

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
                .subject(dsa).title("Time & Space Complexity + Basic Math").description("Big-O notation, loops, GCD, primes").orderIndex(1).estimatedMinutes(60).status(TaskStatus.PENDING).build());
        Topic t2 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Arrays Basics & Prefix Sums").description("Traversal, min/max, running sums, kadane basics").orderIndex(2).estimatedMinutes(75).status(TaskStatus.LOCKED).build());
        Topic t3 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Hashing & HashMap Patterns").description("Frequency maps, complements, anagram grouping").orderIndex(3).estimatedMinutes(75).status(TaskStatus.LOCKED).build());
        Topic t4 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Two Pointers").description("Sorted arrays, pair sums, in-place partitioning").orderIndex(4).estimatedMinutes(75).status(TaskStatus.LOCKED).build());
        Topic t5 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Sliding Window").description("Fixed and variable window subarrays").orderIndex(5).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic t6 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Binary Search").description("Search space reduction, lower/upper bound").orderIndex(6).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic t7 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Linked Lists").description("Fast/slow pointers, reversal, cycle detection").orderIndex(7).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic t8 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Stacks & Queues").description("Monotonic stack, valid parentheses, BFS queue").orderIndex(8).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic t9 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Trees Basics (DFS & BFS)").description("Traversals, height, diameter, level order").orderIndex(9).estimatedMinutes(105).status(TaskStatus.LOCKED).build());
        Topic t10 = topicRepository.save(Topic.builder()
                .subject(dsa).title("Graphs Basics (BFS & DFS)").description("Adjacency list, connected components, grid traversal").orderIndex(10).estimatedMinutes(120).status(TaskStatus.LOCKED).build());

        Topic j1 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Core Java & OOPs").description("Classes, interfaces, immutability, records").orderIndex(1).estimatedMinutes(75).status(TaskStatus.PENDING).build());
        Topic j2 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Collections & Streams (Java 21)").description("List, Map, Set, Stream API, Optional").orderIndex(2).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic j3 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Spring Boot & REST APIs").description("IoC, DI, Controllers, Validation, Exception Handling").orderIndex(3).estimatedMinutes(90).status(TaskStatus.LOCKED).build());
        Topic j4 = topicRepository.save(Topic.builder()
                .subject(javaBackend).title("Spring Data JPA & JWT Security").description("Entities, Repositories, Stateless Auth").orderIndex(4).estimatedMinutes(105).status(TaskStatus.LOCKED).build());

        Topic s1 = topicRepository.save(Topic.builder()
                .subject(sql).title("SQL Basics: SELECT & Filtering").description("WHERE, ORDER BY, LIMIT, DISTINCT").orderIndex(1).estimatedMinutes(60).status(TaskStatus.PENDING).build());
        Topic s2 = topicRepository.save(Topic.builder()
                .subject(sql).title("Aggregations & GROUP BY").description("COUNT, SUM, AVG, HAVING").orderIndex(2).estimatedMinutes(60).status(TaskStatus.LOCKED).build());
        Topic s3 = topicRepository.save(Topic.builder()
                .subject(sql).title("Joins & Window Functions").description("INNER/LEFT JOIN, RANK, ROW_NUMBER").orderIndex(3).estimatedMinutes(75).status(TaskStatus.LOCKED).build());

        seedTasks(t1, Platform.LEETCODE,
                "Fizz Buzz", "https://leetcode.com/problems/fizz-buzz/",
                "Count Primes", "https://leetcode.com/problems/count-primes/",
                "Pow(x, n)", "https://leetcode.com/problems/powx-n/");
        seedTasks(t2, Platform.LEETCODE,
                "Running Sum of 1d Array", "https://leetcode.com/problems/running-sum-of-1d-array/",
                "Maximum Subarray", "https://leetcode.com/problems/maximum-subarray/",
                "Product of Array Except Self", "https://leetcode.com/problems/product-of-array-except-self/");
        seedTasks(t3, Platform.LEETCODE,
                "Two Sum", "https://leetcode.com/problems/two-sum/",
                "Group Anagrams", "https://leetcode.com/problems/group-anagrams/",
                "Longest Consecutive Sequence", "https://leetcode.com/problems/longest-consecutive-sequence/");
        seedTasks(t4, Platform.LEETCODE,
                "Valid Palindrome", "https://leetcode.com/problems/valid-palindrome/",
                "Two Sum II - Input Array Is Sorted", "https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/",
                "3Sum", "https://leetcode.com/problems/3sum/");
        seedTasks(t5, Platform.LEETCODE,
                "Best Time to Buy and Sell Stock", "https://leetcode.com/problems/best-time-to-buy-and-sell-stock/",
                "Longest Substring Without Repeating Characters", "https://leetcode.com/problems/longest-substring-without-repeating-characters/",
                "Minimum Window Substring", "https://leetcode.com/problems/minimum-window-substring/");
        seedTasks(t6, Platform.LEETCODE,
                "Binary Search", "https://leetcode.com/problems/binary-search/",
                "Search in Rotated Sorted Array", "https://leetcode.com/problems/search-in-rotated-sorted-array/",
                "Median of Two Sorted Arrays", "https://leetcode.com/problems/median-of-two-sorted-arrays/");
        seedTasks(t7, Platform.LEETCODE,
                "Reverse Linked List", "https://leetcode.com/problems/reverse-linked-list/",
                "Linked List Cycle II", "https://leetcode.com/problems/linked-list-cycle-ii/",
                "Merge k Sorted Lists", "https://leetcode.com/problems/merge-k-sorted-lists/");
        seedTasks(t8, Platform.LEETCODE,
                "Valid Parentheses", "https://leetcode.com/problems/valid-parentheses/",
                "Daily Temperatures", "https://leetcode.com/problems/daily-temperatures/",
                "Largest Rectangle in Histogram", "https://leetcode.com/problems/largest-rectangle-in-histogram/");
        seedTasks(t9, Platform.LEETCODE,
                "Invert Binary Tree", "https://leetcode.com/problems/invert-binary-tree/",
                "Binary Tree Level Order Traversal", "https://leetcode.com/problems/binary-tree-level-order-traversal/",
                "Serialize and Deserialize Binary Tree", "https://leetcode.com/problems/serialize-and-deserialize-binary-tree/");
        seedTasks(t10, Platform.LEETCODE,
                "Flood Fill", "https://leetcode.com/problems/flood-fill/",
                "Number of Islands", "https://leetcode.com/problems/number-of-islands/",
                "Word Ladder", "https://leetcode.com/problems/word-ladder/");

        seedTasks(j1, Platform.BACKEND,
                "Design Immutable Class in Java", "https://docs.oracle.com/javase/tutorial/essential/concurrency/immutable.html",
                "Implement Custom Exception Hierarchy", "https://docs.oracle.com/javase/tutorial/essential/exceptions/",
                "Design Parking Lot OOPs", "https://refactoring.guru/design-patterns");
        seedTasks(j2, Platform.BACKEND,
                "Frequency Counter with HashMap & Streams", "https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html",
                "Implement LRU Cache in Java", "https://leetcode.com/problems/lru-cache/",
                "Custom Concurrent Rate Limiter", "https://refactoring.guru/design-patterns");
        seedTasks(j3, Platform.BACKEND,
                "Build CRUD REST API with Validation", "https://spring.io/guides/gs/rest-service/",
                "Global Exception Handler with @RestControllerAdvice", "https://spring.io/guides/tutorials/rest/",
                "Design Idempotent Payment Webhook", "https://spring.io/projects/spring-boot");
        seedTasks(j4, Platform.BACKEND,
                "JPA Entity Relationships & Pagination", "https://spring.io/guides/gs/accessing-data-jpa/",
                "Implement JWT Stateless Auth Filter", "https://spring.io/guides/topicals/spring-security-architecture/",
                "Role-Based Access Control Audit Trail", "https://spring.io/projects/spring-security");

        seedTasks(s1, Platform.SQL,
                "Recyclable and Low Fat Products", "https://leetcode.com/problems/recyclable-and-low-fat-products/",
                "Big Countries", "https://leetcode.com/problems/big-countries/",
                "Article Views I", "https://leetcode.com/problems/article-views-i/");
        seedTasks(s2, Platform.SQL,
                "Number of Unique Subjects", "https://leetcode.com/problems/number-of-unique-subjects-taught-by-each-teacher/",
                "Classes More Than 5 Students", "https://leetcode.com/problems/classes-more-than-5-students/",
                "Monthly Transactions I", "https://leetcode.com/problems/monthly-transactions-i/");
        seedTasks(s3, Platform.SQL,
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

    @Transactional
    public void deleteSubject(User user, Long subjectId) {
        Subject subject = getOwnedSubject(subjectId, user.getId());
        List<Topic> topics = topicRepository.findBySubjectIdOrderByOrderIndexAsc(subject.getId());
        for (Topic topic : topics) {
            studySlotRepository.deleteAll(studySlotRepository.findByUserIdOrderByDateAscStartTimeAsc(user.getId())
                    .stream().filter(s -> s.getTopic().getId().equals(topic.getId())).toList());
            practiceTaskRepository.deleteAll(practiceTaskRepository.findByTopicId(topic.getId()));
        }
        topicRepository.deleteAll(topics);
        subjectRepository.delete(subject);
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
