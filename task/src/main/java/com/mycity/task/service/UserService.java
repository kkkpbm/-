package com.mycity.task.service;

import com.mycity.task.entity.User;

import java.util.List;


public interface UserService {
    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    User findByEmail(String email);

    void save(User user);

    User findByUsername(String username);

    User getById(Long userId);

    void updateById(User exisUser);

    List<User> selectAllUser();

    List<Long> findAllAdminIds();

    void addScore(Long acceptUserId, int addScore);

    void deleteById(Long userId);

    java.util.Map<String, Object> getStatistics();
}
