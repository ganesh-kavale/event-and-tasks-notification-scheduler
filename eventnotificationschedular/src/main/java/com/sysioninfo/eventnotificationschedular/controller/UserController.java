package com.sysioninfo.eventnotificationschedular.controller;

import com.sysioninfo.eventnotificationschedular.entity.UserEvent;
import com.sysioninfo.eventnotificationschedular.repository.primarydb.UserEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserEventRepository userRepo;

    @PostMapping("/add")
    public UserEvent addUser(@RequestBody UserEvent user) {
        return userRepo.save(user);
    }

    @GetMapping("/all")
    public List<UserEvent> getAll() {
        return userRepo.findAll();
    }
}
