package abs.co.za.util;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.domain.WorkingHour;
import java.time.*;
import java.util.*;

public class TimeSlotGenerator {
    public static List<TimeSlot> generateTimeSlotsForBranch(Branch branch, LocalDate date) {
        List<TimeSlot> slots = new ArrayList<>();
        if (branch.getWorkingHours() == null) return slots;
        String dayOfWeek = date.getDayOfWeek().name();
        Optional<WorkingHour> workingHourOpt = branch.getWorkingHours().stream()
                .filter(h -> h.getDayOfWeek().equalsIgnoreCase(dayOfWeek))
                .findFirst();
        if (workingHourOpt.isEmpty()) return slots;
        WorkingHour wh = workingHourOpt.get();
        LocalTime start = wh.getOpen();
        LocalTime end = wh.getClose();
        LocalDateTime slotStart = LocalDateTime.of(date, start);
        LocalDateTime slotEnd = slotStart.plusMinutes(30);
        while (!slotEnd.isAfter(LocalDateTime.of(date, end))) {
            TimeSlot slot = TimeSlot.builder()
                    .id(UUID.randomUUID().toString())
                    .startTime(slotStart)
                    .endTime(slotEnd)
                    .isAvailable(true)
                    .branch(branch)
                    .build();
            slots.add(slot);
            slotStart = slotEnd;
            slotEnd = slotStart.plusMinutes(30);
        }
        return slots;
    }
}
