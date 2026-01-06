package abs.co.za.factory;

import abs.co.za.domain.TimeSlot;
import abs.co.za.dto.timeSlotDto.TimeSlotRequestDto;
import abs.co.za.util.Helper;

public class TimeSlotFactory {
    public static TimeSlot createTimeSlot(TimeSlotRequestDto dto) {
        if (dto == null || dto.getStartTime() == null || dto.getEndTime() == null || dto.getIsAvailable() == null) {
            return null;
        }
        if (!Helper.isFutureOrPresent(dto.getStartTime()) || !Helper.isFutureOrPresent(dto.getEndTime())) {
            return null;
        }
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            return null;
        }
        return TimeSlot.builder()
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .isAvailable(dto.getIsAvailable())
                .build();
    }
}
