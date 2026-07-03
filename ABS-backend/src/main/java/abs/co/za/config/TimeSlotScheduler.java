package abs.co.za.config;

import abs.co.za.repository.IBranchRepository;
import abs.co.za.service.IBranchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TimeSlotScheduler {

    private static final int DAYS_AHEAD = 14;

    private final IBranchService branchService;
    private final IBranchRepository branchRepository;

    @Autowired
    public TimeSlotScheduler(IBranchService branchService, IBranchRepository branchRepository) {
        this.branchService = branchService;
        this.branchRepository = branchRepository;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void rollTimeSlotWindow() {
        LocalDate target = LocalDate.now().plusDays(DAYS_AHEAD);
        branchRepository.findAll().forEach(branch ->
            branchService.ensureTimeSlotsForDate(branch.getBranchID(), target)
        );
    }
}
