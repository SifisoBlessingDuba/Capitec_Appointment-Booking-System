package abs.co.za.util;

import abs.co.za.domain.Branch;
import abs.co.za.domain.WorkingHour;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkingHourUtilTest {

    private Branch branchWithHours(String dayOfWeek, LocalTime open, LocalTime close) {
        WorkingHour wh = new WorkingHour(dayOfWeek, open, close);
        return Branch.builder().branchID("b-1").workingHours(List.of(wh)).build();
    }

    // ── within working hours ───────────────────────────────────────────────────

    @Test
    void isTimeSlotWithinWorkingHours_slotStartsAndEndsWithinHours_returnsTrue() {
        // Arrange — branch open Mon 09:00-17:00; slot Mon 10:00-10:30
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(17, 0));
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 10, 0);  // Monday
        LocalDateTime end   = start.plusMinutes(30);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertTrue(result);
    }

    @Test
    void isTimeSlotWithinWorkingHours_slotAtOpenAndClose_returnsTrue() {
        // Arrange — slot exactly fills the opening hours
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(9, 30));
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 9, 0);
        LocalDateTime end   = LocalDateTime.of(2025, 1, 6, 9, 30);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertTrue(result);
    }

    // ── outside working hours ──────────────────────────────────────────────────

    @Test
    void isTimeSlotWithinWorkingHours_slotStartsBeforeOpen_returnsFalse() {
        // Arrange — branch open Mon 09:00; slot Mon 08:30-09:00
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(17, 0));
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 8, 30);
        LocalDateTime end   = LocalDateTime.of(2025, 1, 6, 9, 0);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTimeSlotWithinWorkingHours_slotEndsAfterClose_returnsFalse() {
        // Arrange — branch closes 17:00; slot Mon 16:45-17:15
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(17, 0));
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 16, 45);
        LocalDateTime end   = LocalDateTime.of(2025, 1, 6, 17, 15);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertFalse(result);
    }

    // ── no matching day ────────────────────────────────────────────────────────

    @Test
    void isTimeSlotWithinWorkingHours_noMatchingDayOfWeek_returnsFalse() {
        // Arrange — branch only has MONDAY hours; slot is on TUESDAY
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(17, 0));
        LocalDateTime start = LocalDateTime.of(2025, 1, 7, 10, 0);  // Tuesday
        LocalDateTime end   = start.plusMinutes(30);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertFalse(result);
    }

    // ── null guards ────────────────────────────────────────────────────────────

    @Test
    void isTimeSlotWithinWorkingHours_nullBranch_returnsFalse() {
        // Arrange
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 10, 0);
        LocalDateTime end   = start.plusMinutes(30);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(null, start, end);

        // Assert
        assertFalse(result);
    }

    @Test
    void isTimeSlotWithinWorkingHours_branchWithNullWorkingHours_returnsFalse() {
        // Arrange — branch built without working hours → null list
        Branch branch = Branch.builder().branchID("b-1").build();
        LocalDateTime start = LocalDateTime.of(2025, 1, 6, 10, 0);
        LocalDateTime end   = start.plusMinutes(30);

        // Act
        boolean result = WorkingHourUtil.isTimeSlotWithinWorkingHours(branch, start, end);

        // Assert
        assertFalse(result);
    }
}
