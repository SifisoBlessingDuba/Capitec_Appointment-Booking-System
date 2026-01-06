package abs.co.za.util;

import abs.co.za.domain.Branch;
import abs.co.za.domain.WorkingHour;
import java.time.DayOfWeek;
import java.time.LocalDateTime;

public class WorkingHourUtil {
    public static boolean isTimeSlotWithinWorkingHours(Branch branch, LocalDateTime slotStart, LocalDateTime slotEnd) {
        if (branch == null || branch.getWorkingHours() == null) return false;
        DayOfWeek day = slotStart.getDayOfWeek();
        WorkingHour hours = branch.getWorkingHours().stream()
            .filter(h -> h.getDayOfWeek().equalsIgnoreCase(day.name()))
            .findFirst().orElse(null);
        if (hours == null) return false;
        return !slotStart.toLocalTime().isBefore(hours.getOpen()) && !slotEnd.toLocalTime().isAfter(hours.getClose());
    }
}

