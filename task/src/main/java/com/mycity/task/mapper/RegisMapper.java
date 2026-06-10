package com.mycity.task.mapper;

import com.mycity.task.entity.User;
import org.apache.ibatis.annotations.Param;

public interface RegisMapper {
    User findByUsername(@Param("username") String username);
    User findByPhone(@Param("phone") String phone);
    User findByEmail(@Param("email") String email);
    void save(@Param("user") User user);
}
