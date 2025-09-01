package com.sysioninfo.eventnotificationschedular.scheduler;


import com.sysioninfo.eventnotificationschedular.entity.TaskSchedulerEvent;
import com.sysioninfo.eventnotificationschedular.repository.taskschedulerdb.TaskSchedulerEventRepository;
import com.sysioninfo.eventnotificationschedular.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class SysIOInfoTaskScheduler {

    @Autowired
    private TaskSchedulerEventRepository taskRepo;

    @Autowired
    private EmailService emailService;

    @Scheduled(cron = "00 26 12 * * ?") // Every minute
    public void processScheduledTasks() throws IOException {
        LocalDateTime now = LocalDateTime.now();
//        List<TaskSchedulerEvent> tasks = taskRepo.findByScheduledTimeBeforeAndCompletedFalse(now);
        List<TaskSchedulerEvent> tasks = taskRepo.findAll();

        for (TaskSchedulerEvent task : tasks) {
            System.out.println("Processing task: " + task.getTaskName() + " | Scheduled: " + task.getScheduledTime());

            // Mark as completed (or trigger email/notification)
            task.setCompleted(false);
            taskRepo.save(task);
        }
        String attachmentPath = new ClassPathResource("templates/" + "task-template.html").getFile().getAbsolutePath();
        emailService.sendEmailWithAttachmentWithListOnBrowser("ganeshkavale27@gmail.com", "Regarding Tasks Assigned on " + LocalDateTime.now(), "task-template", tasks, attachmentPath);

        System.out.println("✅ Task Scheduler ran at: " + now + ", tasks processed: " + tasks.size());
    }
}
