package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.application.request.BookSlotRequest;
import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.domain.exception.CandidateAlreadyBookedException;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.exception.SlotNotAvailableException;
import com.interview.scheduler.domain.repository.CandidateRepository;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingService.
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private InterviewSlotRepository slotRepository;

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private InterviewerRepository interviewerRepository;

    @InjectMocks
    private BookingService bookingService;

    private InterviewSlot availableSlot;
    private Candidate candidate;
    private Interviewer interviewer;

    @BeforeEach
    void setUp() {
        interviewer = Interviewer.builder()
            .id(1L)
            .name("John Interviewer")
            .email("john@company.com")
            .maxInterviewsPerWeek(10)
            .active(true)
            .build();

        candidate = Candidate.builder()
            .id(1L)
            .name("Jane Candidate")
            .email("jane@email.com")
            .hasBookedSlot(false)
            .build();

        availableSlot = InterviewSlot.builder()
            .id(1L)
            .interviewerId(1L)
            .startTime(LocalDateTime.now().plusDays(1))
            .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
            .status(SlotStatus.AVAILABLE)
            .version(0)
            .build();
    }

    @Nested
    @DisplayName("Book Slot Tests")
    class BookSlotTests {

        @Test
        @DisplayName("Should successfully book an available slot")
        void shouldBookAvailableSlot() {
            // Given
            BookSlotRequest request = new BookSlotRequest(1L, 0);
            
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
            when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(availableSlot));
            when(interviewerRepository.findById(1L)).thenReturn(Optional.of(interviewer));
            when(slotRepository.countByInterviewerIdAndWeek(any(), any(), any())).thenReturn(0);
            when(slotRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(candidateRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            InterviewSlotDTO result = bookingService.bookSlot(1L, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.status()).isEqualTo(SlotStatus.BOOKED);
            assertThat(result.candidateId()).isEqualTo(1L);
            
            verify(slotRepository).save(any(InterviewSlot.class));
            verify(candidateRepository).save(any(Candidate.class));
        }

        @Test
        @DisplayName("Should throw exception when candidate not found")
        void shouldThrowExceptionWhenCandidateNotFound() {
            // Given
            BookSlotRequest request = new BookSlotRequest(999L, 0);
            when(candidateRepository.findById(999L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> bookingService.bookSlot(1L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Candidate");
        }

        @Test
        @DisplayName("Should throw exception when candidate already has booking")
        void shouldThrowExceptionWhenCandidateAlreadyBooked() {
            // Given
            Candidate bookedCandidate = Candidate.builder()
                .id(1L)
                .name("Already Booked")
                .email("booked@email.com")
                .hasBookedSlot(true)
                .build();
            
            BookSlotRequest request = new BookSlotRequest(1L, 0);
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(bookedCandidate));

            // When/Then
            assertThatThrownBy(() -> bookingService.bookSlot(1L, request))
                .isInstanceOf(CandidateAlreadyBookedException.class);
        }

        @Test
        @DisplayName("Should throw exception when slot not found")
        void shouldThrowExceptionWhenSlotNotFound() {
            // Given
            BookSlotRequest request = new BookSlotRequest(1L, 0);
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
            when(slotRepository.findByIdWithLock(999L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> bookingService.bookSlot(999L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Interview slot");
        }

        @Test
        @DisplayName("Should throw exception when slot is not available")
        void shouldThrowExceptionWhenSlotNotAvailable() {
            // Given
            InterviewSlot bookedSlot = InterviewSlot.builder()
                .id(1L)
                .interviewerId(1L)
                .candidateId(2L)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
                .status(SlotStatus.BOOKED)
                .version(1)
                .build();
            
            BookSlotRequest request = new BookSlotRequest(1L, null);
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
            when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(bookedSlot));

            // When/Then
            assertThatThrownBy(() -> bookingService.bookSlot(1L, request))
                .isInstanceOf(SlotNotAvailableException.class);
        }

        @Test
        @DisplayName("Should throw exception when slot is in the past")
        void shouldThrowExceptionWhenSlotIsInPast() {
            // Given
            InterviewSlot pastSlot = InterviewSlot.builder()
                .id(1L)
                .interviewerId(1L)
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now().minusDays(1).plusHours(1))
                .status(SlotStatus.AVAILABLE)
                .version(0)
                .build();
            
            BookSlotRequest request = new BookSlotRequest(1L, 0);
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));
            when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(pastSlot));

            // When/Then
            assertThatThrownBy(() -> bookingService.bookSlot(1L, request))
                .isInstanceOf(SlotNotAvailableException.class);
        }
    }

    @Nested
    @DisplayName("Slot Status Transition Tests")
    class SlotStatusTransitionTests {

        @Test
        @DisplayName("Should confirm a booked slot")
        void shouldConfirmBookedSlot() {
            // Given
            InterviewSlot bookedSlot = InterviewSlot.builder()
                .id(1L)
                .interviewerId(1L)
                .candidateId(1L)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
                .status(SlotStatus.BOOKED)
                .version(1)
                .build();

            when(slotRepository.findById(1L)).thenReturn(Optional.of(bookedSlot));
            when(slotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            InterviewSlotDTO result = bookingService.confirmSlot(1L);

            // Then
            assertThat(result.status()).isEqualTo(SlotStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Should cancel a slot and release candidate booking")
        void shouldCancelSlotAndReleaseCandidate() {
            // Given
            InterviewSlot bookedSlot = InterviewSlot.builder()
                .id(1L)
                .interviewerId(1L)
                .candidateId(1L)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
                .status(SlotStatus.BOOKED)
                .version(1)
                .build();

            Candidate bookedCandidate = Candidate.builder()
                .id(1L)
                .name("Test Candidate")
                .email("test@email.com")
                .hasBookedSlot(true)
                .build();

            when(slotRepository.findById(1L)).thenReturn(Optional.of(bookedSlot));
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(bookedCandidate));
            when(slotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            InterviewSlotDTO result = bookingService.cancelSlot(1L);

            // Then
            assertThat(result.status()).isEqualTo(SlotStatus.CANCELLED);
            verify(candidateRepository).save(any(Candidate.class));
        }

        @Test
        @DisplayName("Should complete a confirmed slot")
        void shouldCompleteConfirmedSlot() {
            // Given
            InterviewSlot confirmedSlot = InterviewSlot.builder()
                .id(1L)
                .interviewerId(1L)
                .candidateId(1L)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
                .status(SlotStatus.CONFIRMED)
                .version(2)
                .build();

            when(slotRepository.findById(1L)).thenReturn(Optional.of(confirmedSlot));
            when(slotRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            InterviewSlotDTO result = bookingService.completeSlot(1L);

            // Then
            assertThat(result.status()).isEqualTo(SlotStatus.COMPLETED);
        }
    }

    @Nested
    @DisplayName("Query Tests")
    class QueryTests {

        @Test
        @DisplayName("Should get slot by ID with enriched data")
        void shouldGetSlotById() {
            // Given
            when(slotRepository.findById(1L)).thenReturn(Optional.of(availableSlot));
            when(interviewerRepository.findById(1L)).thenReturn(Optional.of(interviewer));

            // When
            InterviewSlotDTO result = bookingService.getSlot(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.interviewerName()).isEqualTo("John Interviewer");
        }
    }
}
