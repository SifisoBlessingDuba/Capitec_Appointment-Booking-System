package abs.co.za.service;

import abs.co.za.domain.*;
import abs.co.za.dto.appointmentDto.AppointmentRequestDto;
import abs.co.za.dto.appointmentDto.AppointmentResponseDto;
import abs.co.za.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AppointmentService implements IAppointmentService {

    private static final DateTimeFormatter EMAIL_FMT = DateTimeFormatter.ofPattern("EEE dd MMM yyyy HH:mm");

    private final IAppointmentRepository appointmentRepository;
    private final ITimeSlotRepository timeSlotRepository;
    private final IUserRepository userRepository;
    private final IBranchRepository branchRepository;
    private final IServiceRepository serviceRepository;
    private final EmailService emailService;

    @Autowired
    public AppointmentService(
            IAppointmentRepository appointmentRepository,
            ITimeSlotRepository timeSlotRepository,
            IUserRepository userRepository,
            IBranchRepository branchRepository,
            IServiceRepository serviceRepository,
            EmailService emailService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public AppointmentResponseDto save(AppointmentRequestDto dto) {
        Appointment appointment = mapToDomain(dto);
        
        TimeSlot timeSlot = appointment.getTimeSlot();
        if (timeSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot select a timeslot in the past.");
        }
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment booked: id={}, user={}", saved.getID(), dto.getUserId());
        sendConfirmationEmail(saved);
        return mapToResponseDto(saved);
    }

    @Override
    @Transactional
    public AppointmentResponseDto update(String appointmentId, AppointmentRequestDto dto) {
        
        Appointment existing = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        
        String newSlotId = dto.getTimeSlotId();
        TimeSlot newSlot = null;
        if (newSlotId != null && !newSlotId.isBlank()) {
            // Keeping the same slot: skip the availability check — it is already marked
            // false because it belongs to this appointment.
            if (existing.getTimeSlot() != null && newSlotId.equals(existing.getTimeSlot().getId())) {
                newSlot = existing.getTimeSlot();
            } else {
                newSlot = timeSlotRepository.findByIdAndIsAvailableTrue(newSlotId).orElse(null);
                if (newSlot == null) {
                    throw new IllegalStateException("New TimeSlot not available");
                }
            }
        } else {
            
            if (dto.getStartTime() == null || dto.getEndTime() == null) {
                throw new IllegalArgumentException("Start and end time must be provided for new timeslots.");
            }
            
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

        
        if (newSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot select a timeslot in the past.");
        }

        
        TimeSlot oldSlot = existing.getTimeSlot();
        if (oldSlot != null && !oldSlot.getId().equals(newSlot.getId())) {
            oldSlot.setIsAvailable(true);
            timeSlotRepository.save(oldSlot);
            newSlot.setIsAvailable(false);
            timeSlotRepository.save(newSlot);
            existing.setTimeSlot(newSlot);
        }

        
        if (dto.getBranchId() != null && !dto.getBranchId().isBlank()) {
            Branch newBranch = branchRepository.findById(dto.getBranchId())
                    .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
            existing.setBranch(newBranch);
        }

        if (dto.getServiceId() != null && !dto.getServiceId().isBlank()) {
            abs.co.za.domain.Service newService = serviceRepository.findById(dto.getServiceId())
                    .orElseThrow(() -> new IllegalArgumentException("Service not found"));
            existing.setService(newService);
        }

        if (dto.getReason() != null) existing.setReason(dto.getReason());

        Appointment saved = appointmentRepository.save(existing);
        log.info("Appointment updated: {}", appointmentId);
        return mapToResponseDto(saved);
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
    public void deleteById(String appointmentId) {
        Appointment existing = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        TimeSlot ts = existing.getTimeSlot();
        if (ts != null) {
            ts.setIsAvailable(true);
            timeSlotRepository.save(ts);
        }
        
        String userEmail = existing.getUser() != null ? existing.getUser().getEmail() : null;
        String firstName = existing.getUser() != null ? existing.getUser().getFirstName() : "";
        String branchName = existing.getBranch() != null ? existing.getBranch().getBranchName() : "";
        String startTime = existing.getTimeSlot() != null ? existing.getTimeSlot().getStartTime().format(EMAIL_FMT) : "";
        appointmentRepository.deleteById(appointmentId);
        log.info("Appointment cancelled: {}", appointmentId);
        if (userEmail != null) {
            emailService.sendBookingCancellation(userEmail, firstName, branchName, startTime);
        }
    }

    private void sendConfirmationEmail(Appointment appt) {
        if (appt.getUser() == null || appt.getUser().getEmail() == null) return;
        String start = appt.getTimeSlot() != null ? appt.getTimeSlot().getStartTime().format(EMAIL_FMT) : "";
        String end   = appt.getTimeSlot() != null ? appt.getTimeSlot().getEndTime().format(EMAIL_FMT) : "";
        emailService.sendBookingConfirmation(
            appt.getUser().getEmail(),
            appt.getUser().getFirstName(),
            appt.getBranch() != null ? appt.getBranch().getBranchName() : "",
            appt.getBranch() != null ? appt.getBranch().getAddress() : "",
            appt.getService() != null ? appt.getService().getName() : "",
            start,
            end,
            appt.getReason()
        );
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
