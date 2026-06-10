package com.mycity.task.mapper;

import com.mycity.task.entity.SecondHandItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SecondHandItemMapper {
    void insert(SecondHandItem item);
    void update(SecondHandItem item);
    void deleteById(Integer id);
    SecondHandItem getById(Integer id);
    List<SecondHandItem> listAll();
    List<SecondHandItem> listByStatus(Integer status);
    List<SecondHandItem> listByCategory(Integer categoryId);
    List<SecondHandItem> listByUserId(Long userId);
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);
    void incrementViewCount(Integer id);
    void incrementCollectCount(Integer id);
    void decrementCollectCount(Integer id);
    int updateStatusWithOptimisticLock(@Param("id") Integer id, @Param("status") Integer status);
}