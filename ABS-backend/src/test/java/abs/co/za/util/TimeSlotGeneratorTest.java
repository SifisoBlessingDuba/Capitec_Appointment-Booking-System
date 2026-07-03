package abs.co.za.util;

import abs.co.za.domain.Branch;
import abs.co.za.domain.TimeSlot;
import abs.co.za.domain.WorkingHour;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotGeneratorTest {

    private Branch branchWithHours(String dayOfWeek, LocalTime open, LocalTime close) {
        WorkingHour wh = new WorkingHour(dayOfWeek, open, close);
        return Branch.builder().branchID("b-1").branchName("Test").workingHours(List.of(wh)).build();
    }

    // ── slot generation ────────────────────────────────────────────────────────

    @Test
    void generateTimeSlotsForBranch_threeHourWindow_generates6Slots() {
        // Arrange — 09:00-12:00 / 30-min slots = 6
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(12, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        assertEquals(6, slots.size());
    }

    @Test
    void generateTimeSlotsForBranch_slotsAre30MinutesLong() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(10, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert — 2 slots from 09:00-10:00
        assertEquals(2, slots.size());
        TimeSlot first = slots.get(0);
        assertEquals(30,
                java.time.Duration.between(first.getStartTime(), first.getEndTime()).toMinutes());
    }

    @Test
    void generateTimeSlotsForBranch_slotsAreContiguous() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(11, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert — each slot starts exactly where the previous one ended
        for (int i = 1; i < slots.size(); i++) {
            assertEquals(slots.get(i - 1).getEndTime(), slots.get(i).getStartTime());
        }
    }

    @Test
    void generateTimeSlotsForBranch_allSlotsMarkedAvailable() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(10, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        slots.forEach(slot -> assertTrue(slot.isAvailable()));
    }

    @Test
    void generateTimeSlotsForBranch_allSlotsHaveNonNullId() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(10, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        slots.forEach(slot -> assertNotNull(slot.getId()));
    }

    @Test
    void generateTimeSlotsForBranch_allSlotsLinkedToBranch() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(10, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        slots.forEach(slot -> assertEquals(branch, slot.getBranch()));
    }

    @Test
    void generateTimeSlotsForBranch_firstSlotStartsAtOpenTime() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(10, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        assertEquals(LocalTime.of(9, 0), slots.get(0).getStartTime().toLocalTime());
    }

    @Test
    void generateTimeSlotsForBranch_lastSlotEndsAtCloseTime() {
        // Arrange
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(11, 0));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        TimeSlot last = slots.get(slots.size() - 1);
        assertEquals(LocalTime.of(11, 0), last.getEndTime().toLocalTime());
    }

    // ── no working hours ───────────────────────────────────────────────────────

    @Test
    void generateTimeSlotsForBranch_noMatchingDayOfWeek_returnsEmptyList() {
        // Arrange — branch only has MONDAY hours; request is for TUESDAY
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(17, 0));
        LocalDate tuesday = LocalDate.of(2025, 1, 7);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, tuesday);

        // Assert
        assertTrue(slots.isEmpty());
    }

    @Test
    void generateTimeSlotsForBranch_nullWorkingHours_returnsEmptyList() {
        // Arrange — branch with no working hours
        Branch branch = Branch.builder().branchID("b-1").branchName("Test").build();
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        assertTrue(slots.isEmpty());
    }

    @Test
    void generateTimeSlotsForBranch_partialHourAtEnd_noExtraSlot() {
        // Arrange — 09:00-09:45 → only 1 full 30-min slot (09:00-09:30); 09:30-09:45 is not 30 min
        Branch branch = branchWithHours("MONDAY", LocalTime.of(9, 0), LocalTime.of(9, 45));
        LocalDate monday = LocalDate.of(2025, 1, 6);

        // Act
        List<TimeSlot> slots = TimeSlotGenerator.generateTimeSlotsForBranch(branch, monday);

        // Assert
        assertEquals(1, slots.size());
    }
}
