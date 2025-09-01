package com.sysioninfo.eventnotificationschedular.scheduler;

import com.sysioninfo.eventnotificationschedular.entity.UserEvent;
import com.sysioninfo.eventnotificationschedular.repository.primarydb.UserEventRepository;
import com.sysioninfo.eventnotificationschedular.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Component
public class EventScheduler {

    @Autowired
    private UserEventRepository userRepo;

    @Autowired
    private EmailService emailService;

    // Separate batch sizes per event type
    private static final int BATCH_SIZE_BIRTHDAY = 50;
    private static final int BATCH_SIZE_ANNIVERSARY = 30;
    private static final int BATCH_SIZE_CUSTOM_EVENT = 20;

    // Runs every day at 9 AM
//    ┌───────────── second (0–59)
// │ ┌───────────── minute (0–59)
// │ │ ┌───────────── hour (0–23)
// │ │ │ ┌───────────── day of month (1–31)
// │ │ │ │ ┌───────────── month (1–12)
// │ │ │ │ │ ┌───────────── day of week (0–7) (SUN-SAT)
//            │ │ │ │ │ │
//            * * * * * *
    //runs at 01.05 PM
    // Runs every day at 13:36 (1:36 PM) - adjust as per your cron expression

    @Scheduled(cron = "58 36 12 * * ?") // Run at 14:53 daily
    public void sendEventEmails() {
        LocalDate today = LocalDate.now();
        List<UserEvent> users = userRepo.findAll();
        System.out.println("🚀 Scheduler started at: " + today + ", Total users: " + users.size());

        // 🎂 Birthday Emails
        System.out.println("Birthday done" + users.get(1).getBirthday() + today);

        List<UserEvent> birthdayUsers = users.stream().filter(user -> user.getBirthday() != null && user.getBirthday().getDayOfMonth() == today.getDayOfMonth() && user.getBirthday().getMonthValue() == today.getMonthValue()).toList();
        sendEmailsInBatches(birthdayUsers, BATCH_SIZE_BIRTHDAY, "Happy Birthday 🎉", "email-template");

        System.out.println("Birthday done" + birthdayUsers);

        // 🎊 Work Anniversary Emails
        List<UserEvent> anniversaryUsers = users.stream().filter(user -> user.getWorkAnniversary() != null && user.getWorkAnniversary().getDayOfMonth()==today.getDayOfMonth()  && user.getWorkAnniversary().getMonthValue()==today.getMonthValue()).toList();
        sendEmailsInBatches(anniversaryUsers, BATCH_SIZE_ANNIVERSARY, "Happy Work Anniversary 🎊", "anniversary-template");

        System.out.println("work done");
        // 🎈 Custom Event Emails
        List<UserEvent> customEventUsers = users.stream().filter(user -> user.getCustomEventDate() != null && user.getCustomEventDate().isEqual(today)).toList();
        sendEmailsInBatches(customEventUsers, BATCH_SIZE_CUSTOM_EVENT, null, "event-template");

        System.out.println("✅ Scheduler finished sending emails at: " + today);
    }

    // Generic method to send emails in batches
    private void sendEmailsInBatches(List<UserEvent> users, int batchSize, String subjectPrefix, String templateName) {
        List<List<UserEvent>> batches = chunkList(users, batchSize);

        for (List<UserEvent> batch : batches) {
            for (UserEvent user : batch) {
                System.out.println("Check done1 --> " + user.getName() );

                if (!isValidEmail(user.getEmail())) {
                    System.err.println("❌ Invalid email skipped: " + user.getEmail());
                    continue;
                }

                Map<String, Object> model = new HashMap<>();
                model.put("name", user.getName());
                if (templateName.equals("event-template")) {
                    model.put("event", user.getCustomEventName());
                    subjectPrefix = "Happy " + user.getCustomEventName() + " 🎈";
                }
                    System.out.println("Check done? --> " + user.getCustomEventName() );
                sendEmailWithTemplateSafe(user.getEmail(), subjectPrefix, templateName, model);
            }
        }
    }

    private void sendEmailWithTemplateSafe(String to, String subject, String templateName, Map<String, Object> model) {
        try {
            String attachmentPath = new ClassPathResource("templates/" + templateName + ".html").getFile().getAbsolutePath();
            emailService.sendEmailWithAttachment(to, subject, templateName, model, attachmentPath);
        } catch (IOException e) {
            System.err.println("❌ Failed to load template: " + templateName + " for " + to + ", Error: " + e.getMessage());
        }
    }

    private boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email != null && email.matches(regex);
    }

    private <T> List<List<T>> chunkList(List<T> list, int chunkSize) {
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += chunkSize) {
            chunks.add(list.subList(i, Math.min(list.size(), i + chunkSize)));
        }
        return chunks;
    }
}
