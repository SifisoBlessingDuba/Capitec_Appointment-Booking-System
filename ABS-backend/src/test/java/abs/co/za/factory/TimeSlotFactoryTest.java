package abs.co.za.factory;

import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotFactoryTest {

    @Test
    void createTimeSlot_success() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .isAvailable(true)
                .build();

        TimeSlot timeSlot = TimeSlotFactory.createTimeSlot(dto);

        assertNotNull(timeSlot);
        //assertNotNull(timeSlot.getId());
        assertEquals(dto.getStartTime(), timeSlot.getStartTime());
        assertEquals(dto.getEndTime(), timeSlot.getEndTime());
        assertTrue(timeSlot.isAvailable());
    }

    @Test
    void createTimeSlot_failsWhenStartTimeIsNull() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(null)
                .endTime(LocalDateTime.now())
                .isAvailable(true)
                .build();

        assertNull(TimeSlotFactory.createTimeSlot(dto));
    }

    @Test
    void createTimeSlot_failsWhenEndTimeIsNull() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(LocalDateTime.now())
                .endTime(null)
                .isAvailable(true)
                .build();

        assertNull(TimeSlotFactory.createTimeSlot(dto));
    }

    @Test
    void createTimeSlot_failsWhenIsAvailableIsNull() {
        TimeSlotRequestDto dto = TimeSlotRequestDto.builder()
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(1))
                .isAvailable(null)
                .build();

        assertNull(TimeSlotFactory.createTimeSlot(dto));
    }
}
