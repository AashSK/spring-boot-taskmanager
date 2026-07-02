package com.taskmanager.taskmanager.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/info")
public class InfoController {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.max-tasks-per-page}")
    private String maxTasksPerPage;

    @GetMapping
    public Map<String, Object> getAppInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("appName", appName);
        map.put("appVersion", appVersion);
        map.put("maxTasksPerPage", maxTasksPerPage);
        return map;
    }
}
