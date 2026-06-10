package com.mycity.task.mapper;

import com.mycity.task.entity.ScoreOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ScoreOrderMapper {
    
    int insert(ScoreOrder order);
    
    ScoreOrder getById(@Param("id") Long id);
    
    ScoreOrder getByOrderNo(@Param("orderNo") String orderNo);
    
    List<ScoreOrder> getListByUserId(@Param("userId") Long userId);
    
    List<ScoreOrder> getListByStatus(@Param("status") Integer status);
    
    List<ScoreOrder> listAll();
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("adminRemark") String adminRemark);
    
    int cancelOrder(@Param("id") Long id, @Param("userId") Long userId, @Param("status") Integer status);
}