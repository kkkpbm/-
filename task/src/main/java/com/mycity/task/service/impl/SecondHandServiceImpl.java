package com.mycity.task.service.impl;

import com.mycity.task.entity.SecondHandCategory;
import com.mycity.task.entity.SecondHandItem;
import com.mycity.task.entity.SecondHandOrder;
import com.mycity.task.mapper.SecondHandCategoryMapper;
import com.mycity.task.mapper.SecondHandItemMapper;
import com.mycity.task.mapper.SecondHandOrderMapper;
import com.mycity.task.service.SecondHandService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class SecondHandServiceImpl implements SecondHandService {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandServiceImpl.class);

    @Autowired
    private SecondHandItemMapper itemMapper;

    @Autowired
    private SecondHandOrderMapper orderMapper;

    @Autowired
    private SecondHandCategoryMapper categoryMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    @Transactional
    public void publishItem(SecondHandItem item) {
        logger.info("发布二手商品: title={}, userId={}", item.getTitle(), item.getUserId());
        item.setStatus(0);
        item.setViewCount(0);
        item.setCollectCount(0);
        itemMapper.insert(item);
        logger.info("商品发布成功: id={}", item.getId());
    }

    @Override
    @Transactional
    public void updateItem(SecondHandItem item) {
        logger.info("更新二手商品: id={}", item.getId());
        itemMapper.update(item);
    }

    @Override
    @Transactional
    public void deleteItem(Integer id) {
        logger.info("删除二手商品: id={}", id);
        itemMapper.deleteById(id);
    }

    @Override
    public SecondHandItem getItemById(Integer id) {
        return itemMapper.getById(id);
    }

    @Override
    public List<SecondHandItem> getAllItems() {
        return itemMapper.listAll();
    }

    @Override
    public List<SecondHandItem> getItemsByCategory(Integer categoryId) {
        return itemMapper.listByCategory(categoryId);
    }

    @Override
    public List<SecondHandItem> getItemsByUserId(Long userId) {
        return itemMapper.listByUserId(userId);
    }

    @Override
    @Transactional
    public void updateItemStatus(Integer id, Integer status) {
        logger.info("更新商品状态: id={}, status={}", id, status);
        itemMapper.updateStatus(id, status);
    }

    @Override
    @Transactional
    public void incrementViewCount(Integer id) {
        itemMapper.incrementViewCount(id);
    }

    @Override
    public List<SecondHandCategory> getAllCategories() {
        return categoryMapper.listAll();
    }

    @Override
    public SecondHandCategory getCategoryById(Integer id) {
        return categoryMapper.getById(id);
    }

    @Override
    @Transactional
    public String createOrder(Long buyerId, Integer itemId, String address, String remark) {
        String lockKey = "secondhand:lock:" + itemId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean tryLock = lock.tryLock(1, 10, TimeUnit.SECONDS);
            if (!tryLock) {
                throw new RuntimeException("系统繁忙，请稍后再试");
            }

            logger.info("创建订单: buyerId={}, itemId={}", buyerId, itemId);

            SecondHandItem item = itemMapper.getById(itemId);
            if (item == null) {
                throw new RuntimeException("商品不存在");
            }

            if (item.getUserId().equals(buyerId)) {
                throw new RuntimeException("不能购买自己发布的商品");
            }

            if (item.getStatus() != 0) {
                throw new RuntimeException("商品已售出或已下架");
            }

            int rows = itemMapper.updateStatusWithOptimisticLock(itemId, 1);
            if (rows == 0) {
                throw new RuntimeException("商品已被其他人购买，请刷新重试");
            }

            SecondHandOrder order = new SecondHandOrder();
            order.setOrderNo(generateOrderNo());
            order.setBuyerId(buyerId);
            order.setSellerId(item.getUserId());
            order.setItemId(itemId);
            order.setPrice(item.getPrice());
            order.setStatus(0);
            order.setAddress(address);
            order.setRemark(remark);

            orderMapper.insert(order);

            logger.info("订单创建成功: orderNo={}", order.getOrderNo());
            return order.getOrderNo();

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("系统繁忙，请稍后再试");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("创建订单异常: {}", e.getMessage());
            throw new RuntimeException("创建订单失败");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public SecondHandOrder getOrderById(Integer id) {
        return orderMapper.getById(id);
    }

    @Override
    public SecondHandOrder getOrderByNo(String orderNo) {
        return orderMapper.getByOrderNo(orderNo);
    }

    @Override
    public List<SecondHandOrder> getOrdersByBuyerId(Long buyerId) {
        return orderMapper.listByBuyerId(buyerId);
    }

    @Override
    public List<SecondHandOrder> getOrdersBySellerId(Long sellerId) {
        return orderMapper.listBySellerId(sellerId);
    }

    @Override
    @Transactional
    public void payOrder(Integer orderId) {
        logger.info("支付订单: orderId={}", orderId);
        orderMapper.updatePayTime(orderId);
    }

    @Override
    @Transactional
    public void shipOrder(Integer orderId) {
        logger.info("发货订单: orderId={}", orderId);
        orderMapper.updateShipTime(orderId);
    }

    @Override
    @Transactional
    public void finishOrder(Integer orderId) {
        logger.info("完成订单: orderId={}", orderId);
        orderMapper.updateFinishTime(orderId);
    }

    @Override
    @Transactional
    public void cancelOrder(Integer orderId) {
        logger.info("取消订单: orderId={}", orderId);
        SecondHandOrder order = orderMapper.getById(orderId);
        if (order != null && order.getStatus() == 0) {
            orderMapper.updateStatus(orderId, 4);
            itemMapper.updateStatus(order.getItemId(), 0);
        }
    }

    private String generateOrderNo() {
        String date = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "SH" + date + uuid;
    }
}