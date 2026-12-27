package com.prepai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepai.dto.AiRoadmapRequest;
import com.prepai.dto.SubjectDto;
import com.prepai.entity.*;
import com.prepai.repository.PracticeTaskRepository;
import com.prepai.repository.SubjectRepository;
import com.prepai.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiRoadmapService {

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final PracticeTaskRepository practiceTaskRepository;
    private final TimetableService timetableService;
    private final ActivityLogService activityLogService;
    private final SubjectService subjectService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public List<SubjectDto> generateRoadmap(User user, AiRoadmapRequest request) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new IllegalArgumentException("GEMINI_API_KEY is not configured");
        }

        String subjectsList = (request.getSubjects() == null || request.getSubjects().isEmpty())
                ? "DSA, Java Backend, SQL"
                : String.join(", ", request.getSubjects());

        int targetTopicsPerSubject = Math.max(6, Math.min(25, request.getTotalDays() / 2));

        String prompt = """
                Create a slow, gradual, beginner-friendly placement preparation roadmap for goal: "%s".
                Subjects: %s.
                Daily hours: %.1f, Total days: %d.
                Rules:
                - Generate around %d ordered topics per subject so the plan genuinely spans the full %d days (do NOT rush to advanced topics like Dynamic Programming or Graphs in the first few days).
                - Start every subject from absolute basics (syntax, basic loops/arrays, fundamental methods) in the early days, then gradually move to intermediate patterns, and only place advanced topics at the end.
                - Each topic must be 60-90 minutes and include 3 real practice problems (EASY, MEDIUM, HARD) with valid LeetCode, GeeksforGeeks, or SQL practice URLs.
                Return ONLY valid JSON (no markdown, no explanation) matching this exact schema:
                {
                  "subjects": [
                    {
                      "name": "Subject Name",
                      "priority": "HIGH|MEDIUM|LOW",
                      "weightPercent": 40,
                      "topics": [
                        {
                          "title": "Topic Title",
                          "description": "Short description",
                          "orderIndex": 1,
                          "estimatedMinutes": 90,
                          "tasks": [
                            {"title": "Task 1", "platform": "LEETCODE|SQL|BACKEND", "difficulty": "EASY", "url": "https://leetcode.com/problems/..."},
                            {"title": "Task 2", "platform": "LEETCODE|SQL|BACKEND", "difficulty": "MEDIUM", "url": "https://leetcode.com/problems/..."},
                            {"title": "Task 3", "platform": "LEETCODE|SQL|BACKEND", "difficulty": "HARD", "url": "https://leetcode.com/problems/..."}
                          ]
                        }
                      ]
                    }
                  ]
                }
                """.formatted(request.getGoal(), subjectsList, request.getDailyHours(), request.getTotalDays(), targetTopicsPerSubject, request.getTotalDays());

        RestClient restClient = RestClient.create();
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("responseMimeType", "application/json")
        );

        String rawResponse = restClient.post()
                .uri(geminiApiUrl + "?key=" + geminiApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        persistFromGeminiJson(user, rawResponse);
        activityLogService.log(user, "AI_ROADMAP_GENERATED", "Generated AI roadmap for goal: " + request.getGoal());
        timetableService.generateTimetable(user, request.getTotalDays());
        return subjectService.getUserSubjects(user.getId());
    }

    private void persistFromGeminiJson(User user, String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String text = root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            text = text.replaceAll("^```json\\s*", "").replaceAll("```\\s*$", "").trim();
            JsonNode roadmap = objectMapper.readTree(text);

            for (JsonNode subNode : roadmap.path("subjects")) {
                Subject subject = subjectRepository.save(Subject.builder()
                        .user(user)
                        .name(subNode.path("name").asText("General"))
                        .priority(parsePriority(subNode.path("priority").asText("MEDIUM")))
                        .weightPercent(subNode.path("weightPercent").asInt(30))
                        .build());

                int idx = 1;
                for (JsonNode topicNode : subNode.path("topics")) {
                    int order = topicNode.path("orderIndex").asInt(idx++);
                    Topic topic = topicRepository.save(Topic.builder()
                            .subject(subject)
                            .title(topicNode.path("title").asText("Topic " + order))
                            .description(topicNode.path("description").asText(""))
                            .orderIndex(order)
                            .estimatedMinutes(topicNode.path("estimatedMinutes").asInt(60))
                            .status(order == 1 ? TaskStatus.PENDING : TaskStatus.LOCKED)
                            .build());

                    for (JsonNode taskNode : topicNode.path("tasks")) {
                        practiceTaskRepository.save(PracticeTask.builder()
                                .topic(topic)
                                .title(taskNode.path("title").asText("Practice Problem"))
                                .platform(parsePlatform(taskNode.path("platform").asText("LEETCODE")))
                                .difficulty(parseDifficulty(taskNode.path("difficulty").asText("EASY")))
                                .url(taskNode.path("url").asText("https://leetcode.com"))
                                .unlocked(true)
                                .isCompleted(false)
                                .build());
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse Gemini AI roadmap response: " + e.getMessage());
        }
    }

    private Priority parsePriority(String value) {
        try {
            return Priority.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return Priority.MEDIUM;
        }
    }

    private Platform parsePlatform(String value) {
        try {
            return Platform.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return Platform.LEETCODE;
        }
    }

    private Difficulty parseDifficulty(String value) {
        try {
            return Difficulty.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return Difficulty.EASY;
        }
    }
}
