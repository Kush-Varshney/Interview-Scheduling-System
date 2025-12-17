package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.entity.WeeklyAvailability;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import com.interview.scheduler.domain.repository.WeeklyAvailabilityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for generating interview slots based on interviewer availability.
 */
@Service
@Transactional
public class SlotGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(SlotGenerationService.class);
    private static final int WEEKS_TO_GENERATE = 2;

    private final InterviewSlotRepository slotRepository;
    private final WeeklyAvailabilityRepository availabilityRepository;
    private final InterviewerRepository interviewerRepository;

    public SlotGenerationService(
            InterviewSlotRepository slotRepository,
            WeeklyAvailabilityRepository availabilityRepository,
            InterviewerRepository interviewerRepository) {
        this.slotRepository = slotRepository;
        this.availabilityRepository = availabilityRepository;
        this.interviewerRepository = interviewerRepository;
    }

    /**
     * Generate interview slots for a specific interviewer for the next 2 weeks.
     */
    public List<InterviewSlotDTO> generateSlotsForInterviewer(Long interviewerId) {
        interviewerRepository.findById(interviewerId)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", interviewerId));

        List<WeeklyAvailability> availabilities = availabilityRepository.findActiveByInterviewerId(interviewerId);
        
        if (availabilities.isEmpty()) {
            logger.info("No active availability found for interviewer {}", interviewerId);
            return List.of();
        }

        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusWeeks(WEEKS_TO_GENERATE);
        
        List<InterviewSlot> generatedSlots = new ArrayList<>();

        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            for (WeeklyAvailability availability : availabilities) {
                if (date.getDayOfWeek() == availability.getDayOfWeek()) {
                    List<InterviewSlot> slotsForDay = generateSlotsForDay(interviewerId, date, availability);
                    generatedSlots.addAll(slotsForDay);
                }
            }
        }

        // Filter out slots that already exist (avoid duplicates)
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = endDate.atTime(LocalTime.MAX);
        List<InterviewSlot> existingSlots = slotRepository.findByInterviewerIdAndDateRange(interviewerId, from, to);
        
        List<InterviewSlot> newSlots = generatedSlots.stream()
            .filter(slot -> existingSlots.stream()
                .noneMatch(existing -> 
                    existing.getStartTime().equals(slot.getStartTime()) && 
                    existing.getEndTime().equals(slot.getEndTime())))
            .toList();

        if (!newSlots.isEmpty()) {
            slotRepository.saveAll(newSlots);
            logger.info("Generated {} new slots for interviewer {}", newSlots.size(), interviewerId);
        }

        return newSlots.stream()
            .map(InterviewSlotDTO::fromEntity)
            .toList();
    }

    /**
     * Generate slots for all active interviewers.
     */
    public int generateSlotsForAllInterviewers() {
        List<Long> activeInterviewerIds = interviewerRepository.findAllActive().stream()
            .map(i -> i.getId())
            .toList();

        int totalGenerated = 0;
        for (Long interviewerId : activeInterviewerIds) {
            try {
                List<InterviewSlotDTO> slots = generateSlotsForInterviewer(interviewerId);
                totalGenerated += slots.size();
            } catch (Exception e) {
                logger.error("Error generating slots for interviewer {}: {}", interviewerId, e.getMessage());
            }
        }

        return totalGenerated;
    }

    private List<InterviewSlot> generateSlotsForDay(Long interviewerId, LocalDate date, WeeklyAvailability availability) {
        List<InterviewSlot> slots = new ArrayList<>();
        
        LocalTime currentTime = availability.getStartTime();
        LocalTime endTime = availability.getEndTime();
        int duration = availability.getSlotDurationMinutes();

        while (currentTime.plusMinutes(duration).isBefore(endTime) || 
               currentTime.plusMinutes(duration).equals(endTime)) {
            
            LocalDateTime slotStart = LocalDateTime.of(date, currentTime);
            LocalDateTime slotEnd = slotStart.plusMinutes(duration);

            // Only create future slots
            if (slotStart.isAfter(LocalDateTime.now())) {
                InterviewSlot slot = InterviewSlot.builder()
                    .interviewerId(interviewerId)
                    .startTime(slotStart)
                    .endTime(slotEnd)
                    .build();
                slots.add(slot);
            }

            currentTime = currentTime.plusMinutes(duration);
        }

        return slots;
    }
}
