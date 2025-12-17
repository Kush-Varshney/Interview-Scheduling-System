package com.interview.scheduler.infrastructure.scheduler;

import com.interview.scheduler.application.service.SlotGenerationService;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Scheduled task for automatic slot generation.
 * Runs daily at midnight to generate slots for all active interviewers.
 */
@Component
public class SlotGenerationScheduler {

    private static final Logger log = LoggerFactory.getLogger(SlotGenerationScheduler.class);

    private final SlotGenerationService slotGenerationService;
    private final InterviewerRepository interviewerRepository;

    public SlotGenerationScheduler(
            SlotGenerationService slotGenerationService,
            InterviewerRepository interviewerRepository) {
        this.slotGenerationService = slotGenerationService;
        this.interviewerRepository = interviewerRepository;
    }

    /**
     * Generates slots for all interviewers daily at midnight.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void generateDailySlots() {
        log.info("Starting scheduled slot generation for all interviewers");
        
        List<Interviewer> interviewers = interviewerRepository.findAll();
        int totalGenerated = 0;
        
        for (Interviewer interviewer : interviewers) {
            try {
                int generated = slotGenerationService.generateSlotsForInterviewer(interviewer.getId()).size();
                totalGenerated += generated;
                log.debug("Generated {} slots for interviewer {}", generated, interviewer.getId());
            } catch (Exception e) {
                log.error("Failed to generate slots for interviewer {}: {}", 
                        interviewer.getId(), e.getMessage());
            }
        }
        
        log.info("Completed scheduled slot generation. Total slots created: {}", totalGenerated);
    }
}
