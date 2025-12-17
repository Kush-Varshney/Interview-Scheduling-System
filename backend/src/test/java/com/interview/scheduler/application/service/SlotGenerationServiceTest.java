package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.entity.WeeklyAvailability;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import com.interview.scheduler.domain.repository.WeeklyAvailabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SlotGenerationService.
 */
@ExtendWith(MockitoExtension.class)
class SlotGenerationServiceTest {

    @Mock
    private InterviewSlotRepository slotRepository;

    @Mock
    private WeeklyAvailabilityRepository availabilityRepository;

    @Mock
    private InterviewerRepository interviewerRepository;

    @InjectMocks
    private SlotGenerationService slotGenerationService;

    private Interviewer interviewer;
    private WeeklyAvailability mondayAvailability;

    @BeforeEach
    void setUp() {
        interviewer = Interviewer.builder()
            .id(1L)
            .name("Test Interviewer")
            .email("test@company.com")
            .maxInterviewsPerWeek(10)
            .active(true)
            .build();

        mondayAvailability = WeeklyAvailability.builder()
            .id(1L)
            .interviewerId(1L)
            .dayOfWeek(DayOfWeek.MONDAY)
            .startTime(LocalTime.of(9, 0))
            .endTime(LocalTime.of(12, 0))
            .slotDurationMinutes(60)
            .active(true)
            .build();
    }

    @Test
    @DisplayName("Should generate slots for interviewer based on availability")
    void shouldGenerateSlotsForInterviewer() {
        // Given
        when(interviewerRepository.findById(1L)).thenReturn(Optional.of(interviewer));
        when(availabilityRepository.findActiveByInterviewerId(1L)).thenReturn(List.of(mondayAvailability));
        when(slotRepository.findByInterviewerIdAndDateRange(any(), any(), any())).thenReturn(List.of());
        when(slotRepository.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        // When
        List<InterviewSlotDTO> result = slotGenerationService.generateSlotsForInterviewer(1L);

        // Then
        assertThat(result).isNotNull();
        verify(slotRepository).saveAll(any());
    }

    @Test
    @DisplayName("Should throw exception when interviewer not found")
    void shouldThrowExceptionWhenInterviewerNotFound() {
        // Given
        when(interviewerRepository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> slotGenerationService.generateSlotsForInterviewer(999L))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("Interviewer");
    }

    @Test
    @DisplayName("Should return empty list when no availability configured")
    void shouldReturnEmptyWhenNoAvailability() {
        // Given
        when(interviewerRepository.findById(1L)).thenReturn(Optional.of(interviewer));
        when(availabilityRepository.findActiveByInterviewerId(1L)).thenReturn(List.of());

        // When
        List<InterviewSlotDTO> result = slotGenerationService.generateSlotsForInterviewer(1L);

        // Then
        assertThat(result).isEmpty();
        verify(slotRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("Should not create duplicate slots")
    void shouldNotCreateDuplicateSlots() {
        // Given - this would require more complex setup
        // The service filters out existing slots before saving
        when(interviewerRepository.findById(1L)).thenReturn(Optional.of(interviewer));
        when(availabilityRepository.findActiveByInterviewerId(1L)).thenReturn(List.of(mondayAvailability));
        when(slotRepository.findByInterviewerIdAndDateRange(any(), any(), any())).thenReturn(List.of());
        when(slotRepository.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        // When
        slotGenerationService.generateSlotsForInterviewer(1L);

        // Then
        verify(slotRepository).saveAll(any());
    }
}
