package com.sysioninfo.eventnotificationschedular.repository.taskschedulerdb;

import com.sysioninfo.eventnotificationschedular.entity.TaskSchedulerEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskSchedulerEventRepository extends JpaRepository<TaskSchedulerEvent, Long> {
    List<TaskSchedulerEvent> findByScheduledTimeBeforeAndCompletedFalse(LocalDateTime now);

}
