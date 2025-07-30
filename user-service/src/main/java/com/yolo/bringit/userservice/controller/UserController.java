package com.yolo.bringit.userservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping
public class UserController {
    private Environment env;

    @Autowired
    public UserController(Environment env) {
        this.env = env;
    }

    @GetMapping("/health-check")
    public String status() {
        return String.format("It's Working in User Service"
        + ", port(local.server.port)="+env.getProperty("local.server.port")
        + ", port(server.port)="+env.getProperty("server.port"));
    }
}
