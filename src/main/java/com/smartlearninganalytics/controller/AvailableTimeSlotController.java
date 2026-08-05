package com.smartlearninganalytics.controller;

import com.smartlearninganalytics.dto.AvailableTimeSlotRequestDTO;
import com.smartlearninganalytics.dto.AvailableTimeSlotResponseDTO;
import com.smartlearninganalytics.entity.AvailableTimeSlot;
import com.smartlearninganalytics.service.AvailableTimeSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/available-time-slots")
public class AvailableTimeSlotController {
    private final AvailableTimeSlotService availableTimeSlotService;

    @PostMapping()
    public ResponseEntity<AvailableTimeSlotResponseDTO> createAvailableTimeSlot(@RequestBody AvailableTimeSlotRequestDTO requestDTO) {
        AvailableTimeSlotResponseDTO availableTimeSlotResponseDTO = availableTimeSlotService.create(requestDTO);
        return ResponseEntity.ok(availableTimeSlotResponseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AvailableTimeSlotResponseDTO> getAvailableTimeSlotById(@PathVariable Long id) {
        AvailableTimeSlotResponseDTO availableTimeSlotResponseDTO = availableTimeSlotService.getById(id);
        return ResponseEntity.ok(availableTimeSlotResponseDTO);
    }
    @GetMapping
    public ResponseEntity<List<AvailableTimeSlotResponseDTO>> getByUserId(@RequestParam Long userId) {
        List<AvailableTimeSlotResponseDTO> response = availableTimeSlotService.getByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AvailableTimeSlotResponseDTO> updateAvailableTimeSlot(@PathVariable Long
                                                                                        id, @RequestBody AvailableTimeSlotRequestDTO requestDTO) {
        AvailableTimeSlotResponseDTO availableTimeSlotResponseDTO = availableTimeSlotService.update(id, requestDTO);
        return ResponseEntity.ok(availableTimeSlotResponseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvailableTimeSlot(@PathVariable Long id) {
        availableTimeSlotService.delete(id);
        return ResponseEntity.noContent().build();
    }
}