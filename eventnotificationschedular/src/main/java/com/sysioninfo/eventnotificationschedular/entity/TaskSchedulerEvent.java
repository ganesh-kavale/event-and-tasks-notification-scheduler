package com.sysioninfo.eventnotificationschedular.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "task_scheduler")
public class TaskSchedulerEvent {


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String taskName;

        private String description;

        private LocalDateTime scheduledTime;

        private boolean completed = false;

        // Constructors
        public TaskSchedulerEvent() {
        }

        public TaskSchedulerEvent(String taskName, String description, LocalDateTime scheduledTime) {
            this.taskName = taskName;
            this.description = description;
            this.scheduledTime = scheduledTime;
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTaskName() {
            return taskName;
        }

        public void setTaskName(String taskName) {
            this.taskName = taskName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public LocalDateTime getScheduledTime() {
            return scheduledTime;
        }

        public void setScheduledTime(LocalDateTime scheduledTime) {
            this.scheduledTime = scheduledTime;
        }

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }

}