package com.smartlearninganalytics.service;

import com.smartlearninganalytics.dto.AvailableTimeSlotRequestDTO;
import com.smartlearninganalytics.dto.AvailableTimeSlotResponseDTO;
import com.smartlearninganalytics.entity.AvailableTimeSlot;
import com.smartlearninganalytics.entity.User;
import com.smartlearninganalytics.repository.AvailableTimeSlotRepository;
import com.smartlearninganalytics.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvailableTimeSlotService {
    private final AvailableTimeSlotRepository availableTimeSlotRepository;
    private final UserRepository userRepository;

    public AvailableTimeSlotResponseDTO create(AvailableTimeSlotRequestDTO request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.userId()));
        AvailableTimeSlot availableTimeSlot = AvailableTimeSlot.builder()
                .user(user)
                .dayOfWeek(request.dayOfWeek())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .build();
        AvailableTimeSlot saved = availableTimeSlotRepository.save(availableTimeSlot);
        return new AvailableTimeSlotResponseDTO(
                saved.getId(),
                saved.getUser().getId(),
                saved.getStartTime(),
                saved.getEndTime(),
                saved.getDayOfWeek()
        );
    }

    public AvailableTimeSlotResponseDTO getById(Long id) {
        AvailableTimeSlot availableTimeSlot = availableTimeSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AvailableTimeSlot not found with id: " + id));
        return new AvailableTimeSlotResponseDTO(
                availableTimeSlot.getId(),
                availableTimeSlot.getUser().getId(),
                availableTimeSlot.getStartTime(),
                availableTimeSlot.getEndTime(),
                availableTimeSlot.getDayOfWeek()
        );
    }

    public List<AvailableTimeSlotResponseDTO> getByUserId(Long userId) {
        return availableTimeSlotRepository.findByUserId(userId).stream()
                .map(slot -> new AvailableTimeSlotResponseDTO(
                        slot.getId(),
                        slot.getUser().getId(),
                        slot.getStartTime(),
                        slot.getEndTime(),
                        slot.getDayOfWeek()
                ))
                .toList();
    }

    @Transactional
    public AvailableTimeSlotResponseDTO update(Long id, AvailableTimeSlotRequestDTO request) {
        AvailableTimeSlot availableTimeSlot = availableTimeSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AvailableTimeSlot not found with id: " + id));

        availableTimeSlot.setDayOfWeek(request.dayOfWeek());
        availableTimeSlot.setStartTime(request.startTime());
        availableTimeSlot.setEndTime(request.endTime());

        AvailableTimeSlot updated = availableTimeSlotRepository.save(availableTimeSlot);
        return new AvailableTimeSlotResponseDTO(
                updated.getId(),
                updated.getUser().getId(),
                updated.getStartTime(),
                updated.getEndTime(),
                updated.getDayOfWeek()
        );
    }

    public void delete(Long id) {
        AvailableTimeSlot availableTimeSlot = availableTimeSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AvailableTimeSlot not found with id: " + id));
        availableTimeSlotRepository.delete(availableTimeSlot);
    }
}
