package com.mycity.task.service;

import com.mycity.task.entity.SecondHandCategory;
import com.mycity.task.entity.SecondHandItem;
import com.mycity.task.entity.SecondHandOrder;

import java.util.List;

public interface SecondHandService {
    // 商品相关
    void publishItem(SecondHandItem item);
    void updateItem(SecondHandItem item);
    void deleteItem(Integer id);
    SecondHandItem getItemById(Integer id);
    List<SecondHandItem> getAllItems();
    List<SecondHandItem> getItemsByCategory(Integer categoryId);
    List<SecondHandItem> getItemsByUserId(Long userId);
    void updateItemStatus(Integer id, Integer status);
    void incrementViewCount(Integer id);
    
    // 分类相关
    List<SecondHandCategory> getAllCategories();
    SecondHandCategory getCategoryById(Integer id);
    
    // 订单相关
    String createOrder(Long buyerId, Integer itemId, String address, String remark);
    SecondHandOrder getOrderById(Integer id);
    SecondHandOrder getOrderByNo(String orderNo);
    List<SecondHandOrder> getOrdersByBuyerId(Long buyerId);
    List<SecondHandOrder> getOrdersBySellerId(Long sellerId);
    void payOrder(Integer orderId);
    void shipOrder(Integer orderId);
    void finishOrder(Integer orderId);
    void cancelOrder(Integer orderId);
}
