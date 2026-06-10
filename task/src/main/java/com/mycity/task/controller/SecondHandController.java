package com.mycity.task.controller;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.SecondHandCategory;
import com.mycity.task.entity.SecondHandItem;
import com.mycity.task.entity.SecondHandOrder;
import com.mycity.task.service.SecondHandService;

import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/secondhand")
public class SecondHandController {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandController.class);

    @Autowired
    private SecondHandService secondHandService;

    // ===== 商品接口 =====

    /**
     * 获取所有商品
     */
    @GetMapping("/items")
    public Result<List<SecondHandItem>> getAllItems() {
        try {
            List<SecondHandItem> items = secondHandService.getAllItems();
            return Result.success(items);
        } catch (Exception e) {
            logger.error("获取商品列表失败: {}", e.getMessage());
            return Result.error("获取商品失败");
        }
    }

    /**
     * 获取分类商品
     */
    @GetMapping("/items/category/{categoryId}")
    public Result<List<SecondHandItem>> getItemsByCategory(@PathVariable Integer categoryId) {
        try {
            List<SecondHandItem> items = secondHandService.getItemsByCategory(categoryId);
            return Result.success(items);
        } catch (Exception e) {
            logger.error("获取分类商品失败: {}", e.getMessage());
            return Result.error("获取商品失败");
        }
    }

    /**
     * 获取用户发布的商品
     */
    @GetMapping("/items/user")
    public Result<List<SecondHandItem>> getUserItems(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            List<SecondHandItem> items = secondHandService.getItemsByUserId(userId);
            return Result.success(items);
        } catch (Exception e) {
            logger.error("获取用户商品失败: {}", e.getMessage());
            return Result.error("获取商品失败");
        }
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/item/{id}")
    public Result<SecondHandItem> getItemDetail(@PathVariable Integer id) {
        try {
            SecondHandItem item = secondHandService.getItemById(id);
            if (item != null) {
                secondHandService.incrementViewCount(id);
                return Result.success(item);
            }
            return Result.error("商品不存在");
        } catch (Exception e) {
            logger.error("获取商品详情失败: {}", e.getMessage());
            return Result.error("获取商品失败");
        }
    }

    /**
     * 发布商品
     */
    @PostMapping("/item/publish")
    public Result publishItem(@RequestHeader("Authorization") String tokenHeader,
                              @RequestBody SecondHandItem item) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            item.setUserId(userId);
            secondHandService.publishItem(item);
            return Result.success("发布成功，请等待审核");
        } catch (Exception e) {
            logger.error("发布商品失败: {}", e.getMessage());
            return Result.error("发布失败");
        }
    }

    /**
     * 更新商品
     */
    @PutMapping("/item/{id}")
    public Result updateItem(@RequestHeader("Authorization") String tokenHeader,
                             @PathVariable Integer id,
                             @RequestBody SecondHandItem item) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            SecondHandItem existing = secondHandService.getItemById(id);
            if (existing == null) {
                return Result.error("商品不存在");
            }
            if (!existing.getUserId().equals(userId)) {
                return Result.error("无权修改此商品");
            }

            item.setId(id);
            item.setUserId(userId);
            secondHandService.updateItem(item);
            return Result.success("更新成功");
        } catch (Exception e) {
            logger.error("更新商品失败: {}", e.getMessage());
            return Result.error("更新失败");
        }
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/item/{id}")
    public Result deleteItem(@RequestHeader("Authorization") String tokenHeader,
                             @PathVariable Integer id) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            SecondHandItem item = secondHandService.getItemById(id);
            if (item == null) {
                return Result.error("商品不存在");
            }
            if (!item.getUserId().equals(userId)) {
                return Result.error("无权删除此商品");
            }

            secondHandService.deleteItem(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除商品失败: {}", e.getMessage());
            return Result.error("删除失败");
        }
    }

    // ===== 分类接口 =====

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public Result<List<SecondHandCategory>> getAllCategories() {
        try {
            List<SecondHandCategory> categories = secondHandService.getAllCategories();
            return Result.success(categories);
        } catch (Exception e) {
            logger.error("获取分类失败: {}", e.getMessage());
            return Result.error("获取分类失败");
        }
    }

    // ===== 订单接口 =====

    /**
     * 创建订单
     */
    @PostMapping("/order/create")
    public Result createOrder(@RequestHeader("Authorization") String tokenHeader,
                              @RequestBody Map<String, Object> request) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            Integer itemId = ((Number) request.get("itemId")).intValue();
            String address = (String) request.get("address");
            String remark = (String) request.get("remark");

            String orderNo = secondHandService.createOrder(userId, itemId, address, remark);
            return Result.success(orderNo);
        } catch (RuntimeException e) {
            logger.error("创建订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            logger.error("创建订单失败: {}", e.getMessage());
            return Result.error("创建订单失败");
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/order/{orderNo}")
    public Result<SecondHandOrder> getOrderDetail(@RequestHeader("Authorization") String tokenHeader,
                                                   @PathVariable String orderNo) {
        try {
            secondHandService.getOrderByNo(orderNo);
            SecondHandOrder order = secondHandService.getOrderByNo(orderNo);
            if (order != null) {
                return Result.success(order);
            }
            return Result.error("订单不存在");
        } catch (Exception e) {
            logger.error("获取订单详情失败: {}", e.getMessage());
            return Result.error("获取订单失败");
        }
    }

    /**
     * 获取我的订单（买家）
     */
    @GetMapping("/orders/buyer")
    public Result<List<SecondHandOrder>> getBuyerOrders(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            List<SecondHandOrder> orders = secondHandService.getOrdersByBuyerId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("获取买家订单失败: {}", e.getMessage());
            return Result.error("获取订单失败");
        }
    }

    /**
     * 获取我的订单（卖家）
     */
    @GetMapping("/orders/seller")
    public Result<List<SecondHandOrder>> getSellerOrders(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = ((Integer) claims.get("userId")).longValue();

            List<SecondHandOrder> orders = secondHandService.getOrdersBySellerId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("获取卖家订单失败: {}", e.getMessage());
            return Result.error("获取订单失败");
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/order/{orderId}/pay")
    public Result payOrder(@RequestHeader("Authorization") String tokenHeader,
                           @PathVariable Integer orderId) {
        try {
            secondHandService.payOrder(orderId);
            return Result.success("支付成功");
        } catch (Exception e) {
            logger.error("支付订单失败: {}", e.getMessage());
            return Result.error("支付失败");
        }
    }

    /**
     * 发货
     */
    @PostMapping("/order/{orderId}/ship")
    public Result shipOrder(@RequestHeader("Authorization") String tokenHeader,
                            @PathVariable Integer orderId) {
        try {
            secondHandService.shipOrder(orderId);
            return Result.success("发货成功");
        } catch (Exception e) {
            logger.error("发货失败: {}", e.getMessage());
            return Result.error("发货失败");
        }
    }

    /**
     * 确认收货
     */
    @PostMapping("/order/{orderId}/finish")
    public Result finishOrder(@RequestHeader("Authorization") String tokenHeader,
                              @PathVariable Integer orderId) {
        try {
            secondHandService.finishOrder(orderId);
            return Result.success("交易完成");
        } catch (Exception e) {
            logger.error("确认收货失败: {}", e.getMessage());
            return Result.error("确认失败");
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/order/{orderId}/cancel")
    public Result cancelOrder(@RequestHeader("Authorization") String tokenHeader,
                              @PathVariable Integer orderId) {
        try {
            secondHandService.cancelOrder(orderId);
            return Result.success("取消成功");
        } catch (Exception e) {
            logger.error("取消订单失败: {}", e.getMessage());
            return Result.error("取消失败");
        }
    }
}
