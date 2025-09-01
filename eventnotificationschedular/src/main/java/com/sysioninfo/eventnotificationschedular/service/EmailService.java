package com.sysioninfo.eventnotificationschedular.service;

import com.sysioninfo.eventnotificationschedular.entity.TaskSchedulerEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

//    public void sendEmail(String to, String subject, String template, String name, String eventName) {
//        try {
//            MimeMessage message = mailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message, true);
//
//            String htmlTemplate = Files.readString(new ClassPathResource("templates/email-template.html").getFile().toPath());
//            htmlTemplate = htmlTemplate.replace("{{name}}", name);
//            htmlTemplate = htmlTemplate.replace("{{event}}", eventName);
//
//            helper.setTo(to);
//            helper.setSubject(subject);
//            helper.setText(htmlTemplate, true);
//
//            mailSender.send(message);
//            System.out.println("✅ Email sent to " + to);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    @Autowired
    private SpringTemplateEngine templateEngine;


    @Async("emailExecutor")
    public void sendEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process(templateName, context);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("✅ Email sent to " + to);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Send Email with attachment
     */

    @Async("emailExecutor")
    public void sendEmailWithAttachment(String to, String subject, String templateName,
                                        Map<String, Object> variables, String attachmentPath) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            // true => multipart (required for attachments)
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            // Prepare Thymeleaf template
            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = templateEngine.process(templateName, context);

            // Set email fields
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            // Attach file if path is given
            if (attachmentPath != null) {
                FileSystemResource file = new FileSystemResource(new File(attachmentPath));
                if (file.exists()) {
                    helper.addAttachment(file.getFilename(), file);
                    System.out.println("📎 Attached file: " + file.getFilename());

                    //Another way to get file using path
//                    FileSystemResource file = new FileSystemResource(new ClassPathResource("templates/email-template.html").getFile());
//                    helper.addAttachment("email-template.html", file);

                } else {
                    System.out.println("⚠️ Attachment not found: " + attachmentPath);
                }
            }
            System.out.println(" ✅ Email sent to check" + to);

            // Send email
            mailSender.send(message);
            System.out.println(Thread.currentThread().getName() + " ✅ Email sent to " + to);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Async("emailExecutor")
    public void sendEmailWithAttachmentWithListOnBrowser(String to, String subject, String templateName,
                                                         List<TaskSchedulerEvent> tasks, String attachmentPath) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            // true => multipart (required for attachments)
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            // Prepare Thymeleaf template
            Context context = new Context();
            context.setVariable("tasks",tasks);

            String htmlContent = templateEngine.process(templateName, context);

            // Set email fields
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            // Attach file if path is given
            if (attachmentPath != null) {
                FileSystemResource file = new FileSystemResource(new File(attachmentPath));
                if (file.exists()) {
                    helper.addAttachment(file.getFilename(), file);
                    System.out.println("📎 Attached file: " + file.getFilename());

                    //Another way to get file using path
//                    FileSystemResource file = new FileSystemResource(new ClassPathResource("templates/email-template.html").getFile());
//                    helper.addAttachment("email-template.html", file);

                } else {
                    System.out.println("⚠️ Attachment not found: " + attachmentPath);
                }
            }
            System.out.println(" ✅ Email sent to check" + to);

            // Send email
            mailSender.send(message);
            System.out.println(Thread.currentThread().getName() + " ✅ Email sent to " + to);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
