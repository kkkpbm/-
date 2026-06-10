package com.mycity.task.mapper;

import com.mycity.task.entity.ServiceModule;
import java.util.List;

public interface ModuleMapper {
    // 返回 List 列表
    List<ServiceModule> getModuleList();
}