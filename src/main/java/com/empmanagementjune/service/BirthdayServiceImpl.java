package com.empmanagementjune.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.empmanagementjune.entity.Employee;
import com.empmanagementjune.repository.EmployeeRepository;

@Service
public class BirthdayServiceImpl implements BirthdayService {

    private static final Logger log =
            LoggerFactory.getLogger(BirthdayServiceImpl.class);

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    private final EmployeeRepository repository;

    private final ObjectProvider<JavaMailSender> mailSender;

    private final String from;

    public BirthdayServiceImpl(
            EmployeeRepository repository,
            ObjectProvider<JavaMailSender> mailSender,
            @Value("${spring.mail.username:}") String from) {

        this.repository = repository;
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public List<Employee> todaysBirthdays() {

        LocalDate today = LocalDate.now(ZONE);

        List<Employee> list = new ArrayList<>(
                repository.findByBirthday(
                        today.getMonthValue(),
                        today.getDayOfMonth()
                )
        );

        // 29 February birthdays are wished on 28 February
        // in non-leap years.

        if (!today.isLeapYear()
                && today.getMonthValue() == 2
                && today.getDayOfMonth() == 28) {

            list.addAll(repository.findByBirthday(2, 29));
        }

        return list;
    }

    // Runs every day at 9:00 AM IST.

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    public void scheduledWish() {

        log.info("Birthday wishes sent: {}", wishAll());
    }

    @Override
    public int wishAll() {

        int sent = 0;

        for (Employee e : todaysBirthdays()) {

            if (send(e)) {
                sent++;
            }
        }

        return sent;
    }

    @Override
    public void wish(Long employeeId) {

        Employee employee = todaysBirthdays()
                .stream()
                .filter(e -> e.getId().equals(employeeId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No employee with this id has a birthday today"
                ));

        if (!send(employee)) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Mail not sent. Check mail configuration and logs"
            );
        }
    }

    private boolean send(Employee e) {

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {

            log.warn("Mail not configured; no wish sent to employee {}", e.getId());

            return false;
        }

        SimpleMailMessage message = new SimpleMailMessage();

        if (!from.isBlank()) {
            message.setFrom(from);
        }

        message.setTo(e.getEmail());

        message.setSubject("Happy Birthday, " + e.getName() + "!");

        message.setText(
                "Dear " + e.getName()
                + ",\n\nWishing you a very happy birthday and a wonderful year ahead!"
                + "\n\nRegards,\nHR Team"
        );

        try {

            sender.send(message);

            return true;

        } catch (MailException ex) {

            log.error("Could not send wish to employee {}", e.getId(), ex);

            return false;
        }
    }
}
