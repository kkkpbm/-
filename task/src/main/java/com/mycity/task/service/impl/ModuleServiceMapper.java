package com.mycity.task.service.impl;

import com.mycity.task.entity.ServiceModule;
import com.mycity.task.mapper.ModuleMapper;
import com.mycity.task.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModuleServiceMapper implements ModuleService {

    @Autowired
    private ModuleMapper moduleMapper;

    @Override
    public List<ServiceModule> getModuleList() {
        return moduleMapper.getModuleList();
    }
}