package abs.co.za.service;

import abs.co.za.domain.*;
import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AppointmentService implements IAppointmentService {

    private final IAppointmentRepository appointmentRepository;
    private final ITimeSlotRepository timeSlotRepository;
    private final IUserRepository userRepository;
    private final IBranchRepository branchRepository;
    private final IServiceRepository serviceRepository;

    @Autowired
    public AppointmentService(
            IAppointmentRepository appointmentRepository,
            ITimeSlotRepository timeSlotRepository,
            IUserRepository userRepository,
            IBranchRepository branchRepository,
            IServiceRepository serviceRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
    }

    @Override
    @Transactional
    public AppointmentResponseDto save(AppointmentRequestDto dto) {
        Appointment appointment = mapToDomain(dto);
        // Validate timeslot is not in the past
        TimeSlot timeSlot = appointment.getTimeSlot();
        if (timeSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot select a timeslot in the past.");
        }
        Appointment saved = appointmentRepository.save(appointment);
        return mapToResponseDto(saved);
    }

    @Override
    @Transactional
    public AppointmentResponseDto update(String appointmentId, AppointmentRequestDto dto) {
        // find existing appointment by appointmentId
        Appointment existing = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        // determine target timeslot id (may be provided in dto.timeSlotId) or create new slot from start/end
        String newSlotId = dto.getTimeSlotId();
        TimeSlot newSlot = null;
        if (newSlotId != null && !newSlotId.isBlank()) {
            // try to find an available timeslot with this id
            newSlot = timeSlotRepository.findByIdAndIsAvailableTrue(newSlotId).orElse(null);
            // If not available, it's an error - cannot book an unavailable slot
            if (newSlot == null) {
                throw new IllegalStateException("New TimeSlot not available");
            }
        } else {
            // create a new timeslot from provided start/end
            if (dto.getStartTime() == null || dto.getEndTime() == null) {
                throw new IllegalArgumentException("Start and end time must be provided for new timeslots.");
            }
            // ensure branch exists
            Branch branch = existing.getBranch();
            String slotId = UUID.randomUUID().toString();
            newSlot = TimeSlot.builder()
                    .id(slotId)
                    .startTime(dto.getStartTime())
                    .endTime(dto.getEndTime())
                    .isAvailable(false)
                    .branch(branch)
                    .build();
            timeSlotRepository.save(newSlot);
        }

        // validate new slot time
        if (newSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot select a timeslot in the past.");
        }

        // free old slot and assign the new one if different
        TimeSlot oldSlot = existing.getTimeSlot();
        if (oldSlot != null && !oldSlot.getId().equals(newSlot.getId())) {
            oldSlot.setIsAvailable(true);
            timeSlotRepository.save(oldSlot);
            newSlot.setIsAvailable(false);
            timeSlotRepository.save(newSlot);
            existing.setTimeSlot(newSlot);
        }

        // update reason if provided
        if (dto.getReason() != null) existing.setReason(dto.getReason());

        Appointment saved = appointmentRepository.save(existing);
        return mapToResponseDto(saved);
    }

        // Backward-compatible overload for existing tests/callers using the old signature
        public AppointmentResponseDto update(AppointmentRequestDto dto) {
            throw new IllegalArgumentException("Appointment id is required for update.");
        }


    @Override
    public AppointmentResponseDto findById(String id) {
        return appointmentRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElse(null);
    }

    @Override
    public List<AppointmentResponseDto> findAll() {
        return appointmentRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDto> findByUserId(String userId) {
        return appointmentRepository.findByUser_Uuid(userId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(String appointmentId) {
        Appointment existing = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        TimeSlot ts = existing.getTimeSlot();
        if (ts != null) {
            ts.setIsAvailable(true);
            timeSlotRepository.save(ts);
        }
        appointmentRepository.delete(existing);
    }

    private Appointment mapToDomain(AppointmentRequestDto dto) {
        if (dto.getUserId() == null || dto.getBranchId() == null || dto.getServiceId() == null || dto.getTimeSlotId() == null || dto.getReason() == null || dto.getReason().isBlank()) {
            throw new IllegalArgumentException("All required fields must be provided.");
        }
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Branch branch = branchRepository.findById(dto.getBranchId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
        abs.co.za.domain.Service service = serviceRepository.findById(dto.getServiceId())
                .orElseThrow(() -> new IllegalArgumentException("Service not found"));


        TimeSlot timeSlot = timeSlotRepository.findById(dto.getTimeSlotId()).orElse(null);
        if (timeSlot == null) {
            if (dto.getStartTime() == null || dto.getEndTime() == null) {
                throw new IllegalArgumentException("Start and end time must be provided for new timeslots.");
            }
            String slotId = dto.getTimeSlotId();
            if (slotId == null || slotId.isBlank()) {
                slotId = UUID.randomUUID().toString();
            }
            timeSlot = TimeSlot.builder()
                    .id(slotId)
                    .startTime(dto.getStartTime())
                    .endTime(dto.getEndTime())
                    .isAvailable(true)
                    .branch(branch)
                    .build();
            timeSlotRepository.save(timeSlot);
        }
        if (!timeSlot.isAvailable()) {
            throw new IllegalStateException("TimeSlot already booked or not available");
        }
        if (timeSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot select a timeslot in the past.");
        }
        timeSlot.setIsAvailable(false);
        timeSlotRepository.save(timeSlot);
        return Appointment.builder()
                .ID(UUID.randomUUID().toString())
                .user(user)
                .branch(branch)
                .service(service)
                .timeSlot(timeSlot)
                .reason(dto.getReason())
                .createdAt(LocalDateTime.now())
                .build();
    }

    private AppointmentResponseDto mapToResponseDto(Appointment appointment) {
        return AppointmentResponseDto.builder()
                .id(appointment.getID())
                .userId(appointment.getUser() != null ? appointment.getUser().getUuid() : null)
                .branchId(appointment.getBranch() != null ? appointment.getBranch().getBranchID() : null)
                .serviceId(appointment.getService() != null ? appointment.getService().getID() : null)
                .timeSlotId(appointment.getTimeSlot() != null ? appointment.getTimeSlot().getId() : null)
                .timeSlotStart(appointment.getTimeSlot() != null ? appointment.getTimeSlot().getStartTime() : null)
                .timeSlotEnd(appointment.getTimeSlot() != null ? appointment.getTimeSlot().getEndTime() : null)
                .reason(appointment.getReason())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}
