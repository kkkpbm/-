package com.mycity.task.mapper;

import com.mycity.task.entity.TakeawayOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TakeawayOrderMapper {
    void insert(TakeawayOrder order);
    
    TakeawayOrder getById(Long id);
    
    TakeawayOrder getByOrderNo(String orderNo);
    
    List<TakeawayOrder> listByUserId(Long userId);
    
    List<TakeawayOrder> listAll();
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("adminRemark") String adminRemark);
}