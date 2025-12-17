package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.application.dto.PageDTO;
import com.interview.scheduler.application.request.BookSlotRequest;
import com.interview.scheduler.application.request.UpdateSlotRequest;
import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.domain.exception.*;
import com.interview.scheduler.domain.repository.CandidateRepository;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

/**
 * Service for booking and managing interview slots.
 * Implements concurrency-safe booking with both pessimistic and optimistic locking.
 */
@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final InterviewSlotRepository slotRepository;
    private final CandidateRepository candidateRepository;
    private final InterviewerRepository interviewerRepository;

    public BookingService(
            InterviewSlotRepository slotRepository,
            CandidateRepository candidateRepository,
            InterviewerRepository interviewerRepository) {
        this.slotRepository = slotRepository;
        this.candidateRepository = candidateRepository;
        this.interviewerRepository = interviewerRepository;
    }

    /**
     * Book a slot using pessimistic locking for race condition prevention.
     * This method uses SERIALIZABLE isolation to ensure no concurrent modifications.
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public InterviewSlotDTO bookSlot(Long slotId, BookSlotRequest request) {
        logger.info("Attempting to book slot {} for candidate {}", slotId, request.candidateId());

        // 1. Validate candidate exists and hasn't booked a slot
        Candidate candidate = candidateRepository.findById(request.candidateId())
            .orElseThrow(() -> new EntityNotFoundException("Candidate", request.candidateId()));

        if (candidate.hasBookedSlot()) {
            throw new CandidateAlreadyBookedException(request.candidateId());
        }

        // 2. Get slot with pessimistic lock
        InterviewSlot slot = slotRepository.findByIdWithLock(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        // 3. Verify slot is still available
        if (!slot.canBeBooked()) {
            throw new SlotNotAvailableException(slotId);
        }

        // 4. Optimistic locking check if version provided
        if (request.expectedVersion() != null && !request.expectedVersion().equals(slot.getVersion())) {
            throw new ConcurrentModificationException(slotId);
        }

        // 5. Check interviewer's weekly limit
        Interviewer interviewer = interviewerRepository.findById(slot.getInterviewerId())
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", slot.getInterviewerId()));

        int weeklyCount = getWeeklyBookedCount(slot.getInterviewerId(), slot.getStartTime());
        if (!interviewer.canScheduleMoreInterviews(weeklyCount)) {
            throw new InterviewerLimitExceededException(slot.getInterviewerId(), interviewer.getMaxInterviewsPerWeek());
        }

        // 6. Perform booking
        slot.book(request.candidateId());
        candidate.markSlotBooked();

        // 7. Save both entities
        candidateRepository.save(candidate);
        InterviewSlot savedSlot = slotRepository.save(slot);

        // Enrich with names for response
        savedSlot.setInterviewerName(interviewer.getName());
        savedSlot.setCandidateName(candidate.getName());

        logger.info("Successfully booked slot {} for candidate {}", slotId, request.candidateId());
        return InterviewSlotDTO.fromEntity(savedSlot);
    }

    /**
     * Alternative booking using optimistic locking with atomic update.
     */
    @Transactional
    public InterviewSlotDTO bookSlotOptimistic(Long slotId, BookSlotRequest request) {
        logger.info("Attempting optimistic booking of slot {} for candidate {}", slotId, request.candidateId());

        // Validate candidate
        Candidate candidate = candidateRepository.findById(request.candidateId())
            .orElseThrow(() -> new EntityNotFoundException("Candidate", request.candidateId()));

        if (candidate.hasBookedSlot()) {
            throw new CandidateAlreadyBookedException(request.candidateId());
        }

        // Get current version
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        int expectedVersion = request.expectedVersion() != null ? request.expectedVersion() : slot.getVersion();

        // Atomic update with version check
        int updatedRows = slotRepository.bookSlotAtomically(slotId, request.candidateId(), expectedVersion);

        if (updatedRows == 0) {
            throw new ConcurrentModificationException(slotId);
        }

        candidate.markSlotBooked();
        candidateRepository.save(candidate);

        // Return updated slot
        return getSlot(slotId);
    }

    /**
     * Get available slots with cursor-based pagination.
     */
    @Transactional(readOnly = true)
    public PageDTO<InterviewSlotDTO> getAvailableSlots(Long cursor, Integer pageSize, LocalDateTime from, LocalDateTime to) {
        int size = pageSize != null && pageSize > 0 ? Math.min(pageSize, 100) : DEFAULT_PAGE_SIZE;
        
        LocalDateTime fromDate = from != null ? from : LocalDateTime.now();
        LocalDateTime toDate = to != null ? to : LocalDateTime.now().plusWeeks(2);

        // Fetch one extra to determine if there are more results
        List<InterviewSlot> slots = slotRepository.findAvailableSlotsWithCursor(cursor, size + 1, fromDate, toDate);
        
        boolean hasMore = slots.size() > size;
        if (hasMore) {
            slots = slots.subList(0, size);
        }

        // Enrich with interviewer names
        List<InterviewSlotDTO> dtos = slots.stream()
            .map(slot -> {
                interviewerRepository.findById(slot.getInterviewerId())
                    .ifPresent(i -> slot.setInterviewerName(i.getName()));
                return InterviewSlotDTO.fromEntity(slot);
            })
            .toList();

        Long nextCursor = hasMore && !slots.isEmpty() ? slots.get(slots.size() - 1).getId() : null;

        return PageDTO.of(dtos, nextCursor, hasMore, size);
    }

    /**
     * Get a specific slot with enriched data.
     */
    @Transactional(readOnly = true)
    public InterviewSlotDTO getSlot(Long slotId) {
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        interviewerRepository.findById(slot.getInterviewerId())
            .ifPresent(i -> slot.setInterviewerName(i.getName()));
        
        if (slot.getCandidateId() != null) {
            candidateRepository.findById(slot.getCandidateId())
                .ifPresent(c -> slot.setCandidateName(c.getName()));
        }

        return InterviewSlotDTO.fromEntity(slot);
    }

    /**
     * Get slots by interviewer.
     */
    @Transactional(readOnly = true)
    public List<InterviewSlotDTO> getSlotsByInterviewer(Long interviewerId) {
        interviewerRepository.findById(interviewerId)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", interviewerId));

        return slotRepository.findByInterviewerId(interviewerId).stream()
            .map(slot -> {
                if (slot.getCandidateId() != null) {
                    candidateRepository.findById(slot.getCandidateId())
                        .ifPresent(c -> slot.setCandidateName(c.getName()));
                }
                return InterviewSlotDTO.fromEntity(slot);
            })
            .toList();
    }

    /**
     * Get slots by candidate.
     */
    @Transactional(readOnly = true)
    public List<InterviewSlotDTO> getSlotsByCandidate(Long candidateId) {
        candidateRepository.findById(candidateId)
            .orElseThrow(() -> new EntityNotFoundException("Candidate", candidateId));

        return slotRepository.findByCandidateId(candidateId).stream()
            .map(slot -> {
                interviewerRepository.findById(slot.getInterviewerId())
                    .ifPresent(i -> slot.setInterviewerName(i.getName()));
                return InterviewSlotDTO.fromEntity(slot);
            })
            .toList();
    }

    /**
     * Confirm a booked slot.
     */
    @Transactional
    public InterviewSlotDTO confirmSlot(Long slotId) {
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        slot.confirm();
        return InterviewSlotDTO.fromEntity(slotRepository.save(slot));
    }

    /**
     * Cancel a slot and release candidate's booking.
     */
    @Transactional
    public InterviewSlotDTO cancelSlot(Long slotId) {
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        Long candidateId = slot.getCandidateId();
        slot.cancel();

        // Release candidate's booking
        if (candidateId != null) {
            candidateRepository.findById(candidateId)
                .ifPresent(candidate -> {
                    candidate.releaseSlot();
                    candidateRepository.save(candidate);
                });
        }

        return InterviewSlotDTO.fromEntity(slotRepository.save(slot));
    }

    /**
     * Update slot details (meeting link, notes).
     */
    @Transactional
    public InterviewSlotDTO updateSlot(Long slotId, UpdateSlotRequest request) {
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        // Optimistic locking check
        if (request.expectedVersion() != null && !request.expectedVersion().equals(slot.getVersion())) {
            throw new ConcurrentModificationException(slotId);
        }

        if (request.meetingLink() != null) {
            slot.setMeetingLink(request.meetingLink());
        }
        if (request.notes() != null) {
            slot.setNotes(request.notes());
        }

        return InterviewSlotDTO.fromEntity(slotRepository.save(slot));
    }

    /**
     * Complete an interview.
     */
    @Transactional
    public InterviewSlotDTO completeSlot(Long slotId) {
        InterviewSlot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new EntityNotFoundException("Interview slot", slotId));

        slot.complete();
        return InterviewSlotDTO.fromEntity(slotRepository.save(slot));
    }

    private int getWeeklyBookedCount(Long interviewerId, LocalDateTime slotTime) {
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDateTime weekStart = slotTime.with(weekFields.dayOfWeek(), 1).toLocalDate().atStartOfDay();
        LocalDateTime weekEnd = weekStart.plusDays(7);
        
        return slotRepository.countByInterviewerIdAndWeek(interviewerId, weekStart, weekEnd);
    }
}
