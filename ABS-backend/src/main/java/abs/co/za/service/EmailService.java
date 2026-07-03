package abs.co.za.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendWelcome(String to, String firstName) {
        deliver(to,
            "Welcome to Capitec ABS",
            "Hi " + firstName + ",\n\n"
            + "Your account has been created successfully.\n\n"
            + "You can now log in and book appointments at any Capitec branch near you.\n\n"
            + "Capitec ABS Team"
        );
    }

    @Async
    public void sendOtp(String to, String otp) {
        log.info("OTP for {} : {}", to, otp);
        deliver(to,
            "Your Capitec ABS password reset OTP",
            "Your one-time PIN is: " + otp + "\n\n"
            + "This PIN expires in 15 minutes.\n"
            + "If you did not request a password reset, please ignore this email.\n\n"
            + "Capitec ABS Team"
        );
    }

    @Async
    public void sendBookingConfirmation(
            String to,
            String firstName,
            String branchName,
            String branchAddress,
            String serviceName,
            String startTime,
            String endTime,
            String reason
    ) {
        deliver(to,
            "Booking confirmed — " + branchName,
            "Hi " + firstName + ",\n\n"
            + "Your appointment has been confirmed.\n\n"
            + "Branch:    " + branchName + "\n"
            + "Address:   " + branchAddress + "\n"
            + "Service:   " + serviceName + "\n"
            + "Date/Time: " + startTime + " - " + endTime + "\n"
            + "Notes:     " + reason + "\n\n"
            + "Please arrive 5-10 minutes early and bring your ID.\n\n"
            + "To cancel, email ABS@Capitecbank.co.za at least 1 hour before your appointment.\n\n"
            + "Capitec ABS Team"
        );
    }

    @Async
    public void sendBookingCancellation(
            String to,
            String firstName,
            String branchName,
            String startTime
    ) {
        deliver(to,
            "Appointment cancelled — " + branchName,
            "Hi " + firstName + ",\n\n"
            + "Your appointment at " + branchName + " on " + startTime + " has been cancelled.\n\n"
            + "You can book a new appointment at any time on the ABS portal.\n\n"
            + "Capitec ABS Team"
        );
    }

    private void deliver(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Email sent to {} — {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {} — {}: {}", to, subject, e.getMessage());
        }
    }
}
