package com.interview.scheduler.infrastructure.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.scheduler.application.request.BookSlotRequest;
import com.interview.scheduler.application.service.BookingService;
import com.interview.scheduler.application.service.SlotGenerationService;
import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.domain.repository.CandidateRepository;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SlotController with focus on concurrency scenarios.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SlotControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InterviewerRepository interviewerRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private InterviewSlotRepository slotRepository;

    @Autowired
    private BookingService bookingService;

    private Interviewer testInterviewer;
    private InterviewSlot testSlot;

    @BeforeEach
    void setUp() {
        // Create test interviewer
        testInterviewer = Interviewer.builder()
                .name("Test Interviewer")
                .email("interviewer@test.com")
                .maxInterviewsPerWeek(10)
                .build();
        testInterviewer = interviewerRepository.save(testInterviewer);

        // Create test slot
        testSlot = InterviewSlot.builder()
                .interviewerId(testInterviewer.getId())
                .slotDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .status(SlotStatus.AVAILABLE)
                .build();
        testSlot = slotRepository.save(testSlot);
    }

    @Test
    @DisplayName("Should return available slots with cursor-based pagination")
    void getAvailableSlots_WithPagination_ReturnsCorrectPage() throws Exception {
        // Create multiple slots
        for (int i = 0; i < 5; i++) {
            InterviewSlot slot = InterviewSlot.builder()
                    .interviewerId(testInterviewer.getId())
                    .slotDate(LocalDate.now().plusDays(2 + i))
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(11, 0))
                    .status(SlotStatus.AVAILABLE)
                    .build();
            slotRepository.save(slot);
        }

        mockMvc.perform(get("/api/v1/slots/available")
                        .param("pageSize", "3")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.hasMore").value(true))
                .andExpect(jsonPath("$.nextCursor").exists());
    }

    @Test
    @DisplayName("Should successfully book an available slot")
    void bookSlot_WhenAvailable_ReturnsBookedSlot() throws Exception {
        // Create candidate
        Candidate candidate = Candidate.builder()
                .name("Test Candidate")
                .email("candidate@test.com")
                .hasBookedSlot(false)
                .build();
        candidate = candidateRepository.save(candidate);

        BookSlotRequest request = new BookSlotRequest();
        request.setCandidateId(candidate.getId());

        mockMvc.perform(post("/api/v1/slots/{slotId}/book", testSlot.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.candidateId").value(candidate.getId()));
    }

    @Test
    @DisplayName("Should return 409 when slot is already booked")
    void bookSlot_WhenAlreadyBooked_ReturnsConflict() throws Exception {
        // Book the slot first
        Candidate firstCandidate = Candidate.builder()
                .name("First Candidate")
                .email("first@test.com")
                .hasBookedSlot(false)
                .build();
        firstCandidate = candidateRepository.save(firstCandidate);
        
        testSlot = testSlot.toBuilder()
                .candidateId(firstCandidate.getId())
                .status(SlotStatus.BOOKED)
                .build();
        slotRepository.save(testSlot);

        // Try to book with another candidate
        Candidate secondCandidate = Candidate.builder()
                .name("Second Candidate")
                .email("second@test.com")
                .hasBookedSlot(false)
                .build();
        secondCandidate = candidateRepository.save(secondCandidate);

        BookSlotRequest request = new BookSlotRequest();
        request.setCandidateId(secondCandidate.getId());

        mockMvc.perform(post("/api/v1/slots/{slotId}/book", testSlot.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 409 when candidate has already booked a slot")
    void bookSlot_WhenCandidateAlreadyBooked_ReturnsConflict() throws Exception {
        Candidate candidate = Candidate.builder()
                .name("Test Candidate")
                .email("candidate@test.com")
                .hasBookedSlot(true)  // Already booked
                .build();
        candidate = candidateRepository.save(candidate);

        BookSlotRequest request = new BookSlotRequest();
        request.setCandidateId(candidate.getId());

        mockMvc.perform(post("/api/v1/slots/{slotId}/book", testSlot.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should handle concurrent booking attempts correctly")
    void bookSlot_ConcurrentRequests_OnlyOneSucceeds() throws Exception {
        int numberOfCandidates = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfCandidates);
        CountDownLatch latch = new CountDownLatch(numberOfCandidates);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        // Create candidates
        for (int i = 0; i < numberOfCandidates; i++) {
            Candidate candidate = Candidate.builder()
                    .name("Candidate " + i)
                    .email("candidate" + i + "@test.com")
                    .hasBookedSlot(false)
                    .build();
            final Candidate savedCandidate = candidateRepository.save(candidate);

            executor.submit(() -> {
                try {
                    BookSlotRequest request = new BookSlotRequest();
                    request.setCandidateId(savedCandidate.getId());

                    var result = mockMvc.perform(post("/api/v1/slots/{slotId}/book", testSlot.getId())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andReturn();

                    if (result.getResponse().getStatus() == 200) {
                        successCount.incrementAndGet();
                    } else if (result.getResponse().getStatus() == 409) {
                        conflictCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    // Log error
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Only one booking should succeed
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(conflictCount.get()).isEqualTo(numberOfCandidates - 1);
    }

    @Test
    @DisplayName("Should confirm a booked slot")
    void confirmSlot_WhenBooked_ReturnsConfirmedSlot() throws Exception {
        // Book the slot first
        Candidate candidate = Candidate.builder()
                .name("Test Candidate")
                .email("candidate@test.com")
                .hasBookedSlot(true)
                .build();
        candidate = candidateRepository.save(candidate);

        testSlot = testSlot.toBuilder()
                .candidateId(candidate.getId())
                .status(SlotStatus.BOOKED)
                .build();
        testSlot = slotRepository.save(testSlot);

        mockMvc.perform(patch("/api/v1/slots/{slotId}/confirm", testSlot.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Should cancel a booked slot and free candidate")
    void cancelSlot_WhenBooked_ReturnsCancelledSlot() throws Exception {
        // Book the slot first
        Candidate candidate = Candidate.builder()
                .name("Test Candidate")
                .email("candidate@test.com")
                .hasBookedSlot(true)
                .build();
        candidate = candidateRepository.save(candidate);

        testSlot = testSlot.toBuilder()
                .candidateId(candidate.getId())
                .status(SlotStatus.BOOKED)
                .build();
        testSlot = slotRepository.save(testSlot);

        mockMvc.perform(patch("/api/v1/slots/{slotId}/cancel", testSlot.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Verify candidate can book again
        Candidate updatedCandidate = candidateRepository.findById(candidate.getId()).orElseThrow();
        assertThat(updatedCandidate.isHasBookedSlot()).isFalse();
    }
}
