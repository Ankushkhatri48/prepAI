package com.prepai.controller;

import com.prepai.dto.StudySlotDto;
import com.prepai.dto.StudySlotUpdateRequest;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.UserRepository;
import com.prepai.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<StudySlotDto>> getTimetable(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(timetableService.getUserTimetable(user.getId()));
    }

    @PostMapping("/generate")
    public ResponseEntity<List<StudySlotDto>> generate(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(timetableService.generateTimetable(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudySlotDto> updateSlot(Authentication auth,
                                                   @PathVariable Long id,
                                                   @RequestBody StudySlotUpdateRequest request) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(timetableService.updateSlot(user, id, request));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
