package com.interview.scheduler.infrastructure.config;

import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.domain.repository.CandidateRepository;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final InterviewerRepository interviewerRepository;
    private final InterviewSlotRepository slotRepository;
    private final CandidateRepository candidateRepository;

    public DataSeeder(InterviewerRepository interviewerRepository, InterviewSlotRepository slotRepository, CandidateRepository candidateRepository) {
        this.interviewerRepository = interviewerRepository;
        this.slotRepository = slotRepository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void run(String... args) {
        logger.info("Starting data seeding...");

        if (interviewerRepository.findAll().isEmpty()) {
            seedInterviewers();
            seedCandidates();
            seedSlots();
        } else {
            logger.info("Data already exists, skipping seeding.");
        }

        logger.info("Data seeding completed.");
    }

    private void seedInterviewers() {
        Interviewer interviewer1 = Interviewer.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .maxInterviewsPerWeek(5)
                .active(true)
                .build();
        interviewerRepository.save(interviewer1);

        Interviewer interviewer2 = Interviewer.builder()
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .department("Product")
                .maxInterviewsPerWeek(3)
                .active(true)
                .build();
        interviewerRepository.save(interviewer2);
        
        logger.info("Seeded interviewers.");
    }

    private void seedCandidates() {
        Candidate candidate1 = Candidate.builder()
                .name("Alice Brown")
                .email("alice.brown@example.com")
                .position("Senior Engineer")
                .build();
        candidateRepository.save(candidate1);

        Candidate candidate2 = Candidate.builder()
                .name("Bob Wilson")
                .email("bob.wilson@example.com")
                .position("Product Manager")
                .build();
        candidateRepository.save(candidate2);

        logger.info("Seeded candidates.");
    }

    private void seedSlots() {
        List<Interviewer> interviewers = interviewerRepository.findAll();
        if (interviewers.isEmpty()) return;

        Interviewer interviewer = interviewers.get(0);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        
        // Create 3 slots for tomorrow
        for (int i = 9; i < 12; i++) {
             InterviewSlot slot = InterviewSlot.builder()
                    .interviewerId(interviewer.getId())
                    .startTime(LocalDateTime.of(tomorrow, LocalTime.of(i, 0)))
                    .endTime(LocalDateTime.of(tomorrow, LocalTime.of(i + 1, 0)))
                    .status(SlotStatus.AVAILABLE)
                    .build();
             slotRepository.save(slot);
        }
        
        logger.info("Seeded slots.");
    }
}
