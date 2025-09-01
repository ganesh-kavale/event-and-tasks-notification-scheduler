package com.sysioninfo.eventnotificationschedular.repository.primarydb;

import com.sysioninfo.eventnotificationschedular.entity.UserEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserEventRepository extends JpaRepository<UserEvent, Long> {
}
