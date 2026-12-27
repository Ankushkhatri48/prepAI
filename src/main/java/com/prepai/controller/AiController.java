package com.prepai.controller;

import com.prepai.dto.AiRoadmapRequest;
import com.prepai.dto.SubjectDto;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.UserRepository;
import com.prepai.service.AiRoadmapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiRoadmapService aiRoadmapService;
    private final UserRepository userRepository;

    @PostMapping("/generate-roadmap")
    public ResponseEntity<List<SubjectDto>> generateRoadmap(Authentication auth,
                                                            @Valid @RequestBody AiRoadmapRequest request) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(aiRoadmapService.generateRoadmap(user, request));
    }
}
