package com.mycity.task.controller;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.ServiceModule;
import com.mycity.task.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/module")
public class ModuleController {

    @Autowired
    private ModuleService moduleService;

    @GetMapping("/list")
    public Result getModuleList() {
        List<ServiceModule> list = moduleService.getModuleList();
        return Result.success(list);
    }
}