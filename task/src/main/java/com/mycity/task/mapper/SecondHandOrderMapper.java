package com.mycity.task.mapper;

import com.mycity.task.entity.SecondHandOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SecondHandOrderMapper {
    void insert(SecondHandOrder order);
    void update(SecondHandOrder order);
    SecondHandOrder getById(Integer id);
    SecondHandOrder getByOrderNo(String orderNo);
    List<SecondHandOrder> listByBuyerId(Long buyerId);
    List<SecondHandOrder> listBySellerId(Long sellerId);
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);
    void updatePayTime(@Param("id") Integer id);
    void updateShipTime(@Param("id") Integer id);
    void updateFinishTime(@Param("id") Integer id);
}
