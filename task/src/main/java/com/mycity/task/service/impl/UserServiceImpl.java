package com.mycity.task.service.impl;

import com.mycity.task.entity.User;
import com.mycity.task.mapper.InfoMapper;
import com.mycity.task.mapper.RegisMapper;
import com.mycity.task.mapper.UpdateMapper;
import com.mycity.task.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private RegisMapper regisMapper;

    @Autowired
    private InfoMapper infoMapper;

    @Autowired
    private UpdateMapper updateMapper;


    @Override
    public boolean existsByUsername(String username) {
        return regisMapper.findByUsername(username) != null;
    }

    @Override
    public boolean existsByPhone(String phone) {
        logger.info("existsByPhone - regisMapper: {}, phone: {}", regisMapper, phone);
        return regisMapper.findByPhone(phone) != null;
    }

    @Override
    public boolean existsByEmail(String email) {
        return regisMapper.findByEmail(email) != null;
    }

    @Override
    public User findByEmail(String email) {
        return regisMapper.findByEmail(email);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(User user) {
        logger.info("保存用户: username={}, phone={}", user.getUsername(), user.getPhone());
        regisMapper.save(user);
        logger.info("用户保存成功: id={}, username={}", user.getId(), user.getUsername());
    }

    @Override
    public User findByUsername(String username) {
        logger.info("findByUsername - regisMapper: {}, username: {}", regisMapper, username);
        return regisMapper.findByUsername(username);
    }

    @Override
    public User getById(Long userId) {
        logger.info("getById - infoMapper: {}, userId: {}", infoMapper, userId);
        return infoMapper.getById(userId);
    }

    @Override
    public void updateById(User exisUser) {
        logger.info("updateById - updateMapper: {}, exisUser: {}", updateMapper, exisUser);
        updateMapper.updateById(exisUser);
    }

    @Override
    public List<User> selectAllUser() {
        return infoMapper.selectAllUser();
    }

    @Override
    public List<Long> findAllAdminIds() {
        return infoMapper.findAllAdminIds();
    }

    @Override
    public void deleteById(Long userId) {
        infoMapper.deleteById(userId);
    }

    @Override
    public java.util.Map<String, Object> getStatistics() {
        return infoMapper.getStatistics();
    }

    @Override
    @Transactional
    public void addScore(Long acceptUserId, int addScore) {
        // 1. 根据用户ID查询用户
        User user = this.getById(acceptUserId);

        // 2. 判断用户是否存在
        if (user == null) {
            throw new RuntimeException("用户不存在，积分增加失败");
        }

        // 3. 积分 + addScore（处理null情况）
        int currentScore = user.getScore() != null ? user.getScore() : 0;
        user.setScore(currentScore + addScore);

        logger.info("用户{} 积分变动：{} -> {}", acceptUserId, currentScore, currentScore + addScore);

        // 4. 更新到数据库
        this.updateById(user);
    }


}
