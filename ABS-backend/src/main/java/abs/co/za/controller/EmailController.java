package abs.co.za.controller;

import abs.co.za.dto.userDto.EmailRequestDto;
import abs.co.za.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
public class EmailController {
    public final EmailService emailService;

    @Autowired
    public EmailController(JavaMailSender mailSender) {
        this.emailService = new EmailService(mailSender);
    }

    @PostMapping("/send")
    public  ResponseEntity<String> sendEmail(@RequestBody EmailRequestDto request) {
        emailService.sendToEmail(request.getEmail());
        return ResponseEntity.ok("Email sent successfully");
    }
}
