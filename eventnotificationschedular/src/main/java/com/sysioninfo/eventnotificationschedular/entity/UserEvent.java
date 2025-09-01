package com.sysioninfo.eventnotificationschedular.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "user_events")
@Getter
@Setter
public class UserEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    private LocalDate birthday;
    private LocalDate workAnniversary;
    private LocalDate customEventDate;
    private String customEventName;

    // getters & setters
}
