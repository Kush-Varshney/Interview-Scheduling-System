package com.interview.scheduler.domain.entity;

import com.interview.scheduler.domain.enums.SlotStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for InterviewSlot domain entity.
 */
class InterviewSlotTest {

    @Nested
    @DisplayName("Slot Creation Tests")
    class SlotCreationTests {

        @Test
        @DisplayName("Should create slot with valid data")
        void shouldCreateSlotWithValidData() {
            // Given
            LocalDateTime start = LocalDateTime.now().plusDays(1);
            LocalDateTime end = start.plusHours(1);

            // When
            InterviewSlot slot = InterviewSlot.builder()
                .interviewerId(1L)
                .startTime(start)
                .endTime(end)
                .build();

            // Then
            assertThat(slot.getInterviewerId()).isEqualTo(1L);
            assertThat(slot.getStatus()).isEqualTo(SlotStatus.AVAILABLE);
            assertThat(slot.getCandidateId()).isNull();
            assertThat(slot.getVersion()).isZero();
        }

        @Test
        @DisplayName("Should throw exception when start time is after end time")
        void shouldThrowExceptionWhenStartAfterEnd() {
            // Given
            LocalDateTime start = LocalDateTime.now().plusDays(1);
            LocalDateTime end = start.minusHours(1);

            // When/Then
            assertThatThrownBy(() -> InterviewSlot.builder()
                .interviewerId(1L)
                .startTime(start)
                .endTime(end)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start time must be before end time");
        }

        @Test
        @DisplayName("Should throw exception when required fields are missing")
        void shouldThrowExceptionWhenRequiredFieldsMissing() {
            // When/Then
            assertThatThrownBy(() -> InterviewSlot.builder()
                .interviewerId(1L)
                .build())
                .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("Booking Logic Tests")
    class BookingLogicTests {

        @Test
        @DisplayName("Available slot should be bookable")
        void availableSlotShouldBeBookable() {
            // Given
            InterviewSlot slot = createAvailableSlot();

            // Then
            assertThat(slot.isAvailable()).isTrue();
            assertThat(slot.canBeBooked()).isTrue();
        }

        @Test
        @DisplayName("Past slot should not be bookable")
        void pastSlotShouldNotBeBookable() {
            // Given
            InterviewSlot slot = InterviewSlot.builder()
                .interviewerId(1L)
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now().minusDays(1).plusHours(1))
                .build();

            // Then
            assertThat(slot.canBeBooked()).isFalse();
        }

        @Test
        @DisplayName("Should book available slot")
        void shouldBookAvailableSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();

            // When
            slot.book(1L);

            // Then
            assertThat(slot.getStatus()).isEqualTo(SlotStatus.BOOKED);
            assertThat(slot.getCandidateId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw exception when booking non-available slot")
        void shouldThrowExceptionWhenBookingNonAvailableSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();
            slot.book(1L);

            // When/Then
            assertThatThrownBy(() -> slot.book(2L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot be booked");
        }
    }

    @Nested
    @DisplayName("Status Transition Tests")
    class StatusTransitionTests {

        @Test
        @DisplayName("Should confirm booked slot")
        void shouldConfirmBookedSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();
            slot.book(1L);

            // When
            slot.confirm();

            // Then
            assertThat(slot.getStatus()).isEqualTo(SlotStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Should throw exception when confirming non-booked slot")
        void shouldThrowExceptionWhenConfirmingNonBookedSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();

            // When/Then
            assertThatThrownBy(slot::confirm)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only booked slots can be confirmed");
        }

        @Test
        @DisplayName("Should complete confirmed slot")
        void shouldCompleteConfirmedSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();
            slot.book(1L);
            slot.confirm();

            // When
            slot.complete();

            // Then
            assertThat(slot.getStatus()).isEqualTo(SlotStatus.COMPLETED);
        }

        @Test
        @DisplayName("Should cancel slot and clear candidate")
        void shouldCancelSlotAndClearCandidate() {
            // Given
            InterviewSlot slot = createAvailableSlot();
            slot.book(1L);

            // When
            slot.cancel();

            // Then
            assertThat(slot.getStatus()).isEqualTo(SlotStatus.CANCELLED);
            assertThat(slot.getCandidateId()).isNull();
        }

        @Test
        @DisplayName("Should not cancel completed slot")
        void shouldNotCancelCompletedSlot() {
            // Given
            InterviewSlot slot = createAvailableSlot();
            slot.book(1L);
            slot.confirm();
            slot.complete();

            // When/Then
            assertThatThrownBy(slot::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot be cancelled");
        }
    }

    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {

        @Test
        @DisplayName("Should calculate duration in minutes")
        void shouldCalculateDuration() {
            // Given
            LocalDateTime start = LocalDateTime.now().plusDays(1);
            InterviewSlot slot = InterviewSlot.builder()
                .interviewerId(1L)
                .startTime(start)
                .endTime(start.plusMinutes(45))
                .build();

            // Then
            assertThat(slot.getDurationMinutes()).isEqualTo(45);
        }

        @Test
        @DisplayName("Should detect overlapping slots")
        void shouldDetectOverlappingSlots() {
            // Given
            LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10);
            InterviewSlot slot = InterviewSlot.builder()
                .interviewerId(1L)
                .startTime(start)
                .endTime(start.plusHours(1))
                .build();

            // Then - overlaps
            assertThat(slot.overlaps(start.minusMinutes(30), start.plusMinutes(30))).isTrue();
            assertThat(slot.overlaps(start.plusMinutes(30), start.plusMinutes(90))).isTrue();
            
            // Then - no overlap
            assertThat(slot.overlaps(start.minusHours(2), start.minusHours(1))).isFalse();
            assertThat(slot.overlaps(start.plusHours(2), start.plusHours(3))).isFalse();
        }
    }

    private InterviewSlot createAvailableSlot() {
        return InterviewSlot.builder()
            .interviewerId(1L)
            .startTime(LocalDateTime.now().plusDays(1))
            .endTime(LocalDateTime.now().plusDays(1).plusHours(1))
            .build();
    }
}
