package com.hcl.springboot.controller;

import com.hcl.springboot.service.EnvironmentInfoService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatusController {

    private final EnvironmentInfoService infoService;

    public StatusController(EnvironmentInfoService infoService) {
        this.infoService = infoService;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return infoService.getStatusSnapshot();
    }
}
