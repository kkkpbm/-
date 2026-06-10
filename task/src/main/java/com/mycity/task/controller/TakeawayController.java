package com.mycity.task.controller;

import com.mycity.task.entity.*;
import com.mycity.task.mapper.ShopProductMapper;
import com.mycity.task.mapper.TakeawayOrderMapper;
import com.mycity.task.mapper.TakeawayRestaurantMapper;
import com.mycity.task.service.MessageService;
import com.mycity.task.service.UserService;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/takeaway")
public class TakeawayController {

    private static final Logger logger = LoggerFactory.getLogger(TakeawayController.class);

    @Autowired
    private TakeawayRestaurantMapper restaurantMapper;

    @Autowired
    private ShopProductMapper productMapper;

    @Autowired
    private TakeawayOrderMapper orderMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/restaurant/list")
    public Result<List<Map<String, Object>>> listRestaurants() {
        List<TakeawayRestaurant> list = restaurantMapper.listAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (TakeawayRestaurant r : list) {
            if (r.getStatus() == null || r.getStatus() != 1) continue;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("name", r.getName());
            item.put("desc", r.getDescription());
            item.put("icon", r.getIcon());
            item.put("rating", r.getRating() != null ? r.getRating().toString() : "4.5");
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/restaurant/{id}/products")
    public Result<List<Map<String, Object>>> getRestaurantProducts(@PathVariable Long id) {
        TakeawayRestaurant restaurant = restaurantMapper.listAll().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        if (restaurant == null) {
            return Result.error("餐厅不存在");
        }

        List<ShopProduct> products = productMapper.listByRestaurantId(id);
        List<Map<String, Object>> result = new ArrayList<>();
        for (ShopProduct p : products) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("desc", p.getDescription());
            item.put("icon", p.getIcon());
            item.put("price", p.getPrice() != null ? p.getPrice().toString() : "0.00");
            result.add(item);
        }
        return Result.success(result);
    }

    @PostMapping("/order")
    public Result createOrder(
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            Long restaurantId = ((Number) request.get("restaurantId")).longValue();
            String address = (String) request.get("address");
            String phone = (String) request.get("phone");
            String remark = (String) request.get("remark");
            List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

            TakeawayRestaurant restaurant = restaurantMapper.listAll().stream()
                    .filter(r -> r.getId().equals(restaurantId))
                    .findFirst()
                    .orElse(null);

            if (restaurant == null) {
                return Result.error("餐厅不存在");
            }

            BigDecimal totalPrice = BigDecimal.ZERO;
            List<String> productIds = new ArrayList<>();
            List<String> productNames = new ArrayList<>();

            for (Map<String, Object> item : items) {
                Long productId = ((Number) item.get("productId")).longValue();
                Integer quantity = (Integer) item.get("quantity");
                
                ShopProduct product = productMapper.listAll().stream()
                        .filter(p -> p.getId().equals(productId))
                        .findFirst()
                        .orElse(null);

                if (product != null) {
                    BigDecimal price = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
                    totalPrice = totalPrice.add(price.multiply(BigDecimal.valueOf(quantity)));
                    productIds.add(productId.toString());
                    productNames.add(product.getName() + "x" + quantity);
                }
            }

            String orderNo = generateOrderNo();
            
            TakeawayOrder order = new TakeawayOrder();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setRestaurantId(restaurantId);
            order.setRestaurantName(restaurant.getName());
            order.setProductIds(String.join(",", productIds));
            order.setProductNames(String.join(", ", productNames));
            order.setTotalPrice(totalPrice);
            order.setStatus(0);
            order.setAddress(address);
            order.setPhone(phone);
            order.setRemark(remark);
            order.setCreateTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());

            orderMapper.insert(order);

            logger.info("用户{} 下单成功，订单号：{}，金额：{}", userId, orderNo, totalPrice);

            // 发送通知给管理员
            String content = "用户下单：" + restaurant.getName() + "，订单号：" + orderNo + "，金额：" + totalPrice;
            List<Long> adminIds = userService.findAllAdminIds();
            for (Long adminId : adminIds) {
                Message message = new Message();
                message.setUserId(adminId);
                message.setContent(content);
                message.setIsRead(0);
                message.setType(1);
                messageService.save(message);
                redisTemplate.opsForValue().increment("admin:unread:" + adminId);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("orderNo", orderNo);
            data.put("totalPrice", totalPrice);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("下单失败: {}", e.getMessage());
            return Result.error("下单失败");
        }
    }

    @GetMapping("/order/my")
    public Result<List<TakeawayOrder>> getMyOrders(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            List<TakeawayOrder> orders = orderMapper.listByUserId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("获取订单失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @GetMapping("/admin/orders")
    public Result<List<Map<String, Object>>> getAllOrders(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            List<TakeawayOrder> orders = orderMapper.listAll();
            List<Map<String, Object>> result = new ArrayList<>();
            for (TakeawayOrder order : orders) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", order.getId());
                item.put("orderNo", order.getOrderNo());
                item.put("restaurantName", order.getRestaurantName());
                item.put("productNames", order.getProductNames());
                item.put("totalPrice", order.getTotalPrice());
                item.put("status", order.getStatus());
                item.put("address", order.getAddress());
                item.put("phone", order.getPhone());
                item.put("remark", order.getRemark());
                item.put("adminRemark", order.getAdminRemark());
                item.put("createTime", order.getCreateTime());
                item.put("updateTime", order.getUpdateTime());
                
                User user = userService.getById(order.getUserId());
                item.put("userName", user != null ? user.getUsername() : order.getUserId().toString());
                
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取订单失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @PostMapping("/admin/order/{id}/status")
    public Result updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            Integer status = (Integer) request.get("status");
            String adminRemark = (String) request.get("adminRemark");

            TakeawayOrder order = orderMapper.getById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }

            orderMapper.updateStatus(id, status, adminRemark);

            // 发送通知给用户
            String statusText = getStatusText(status);
            Message userMsg = new Message();
            userMsg.setUserId(order.getUserId());
            userMsg.setContent("您的外卖订单「" + order.getOrderNo() + "」状态已更新为：" + statusText);
            userMsg.setIsRead(0);
            userMsg.setType(1);
            messageService.save(userMsg);

            logger.info("管理员更新订单状态，订单ID：{}，状态：{}", id, status);
            return Result.success("操作成功");
        } catch (Exception e) {
            logger.error("更新订单状态失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    private String getStatusText(Integer status) {
        Map<Integer, String> map = new HashMap<>();
        map.put(0, "待接单");
        map.put(1, "已接单");
        map.put(2, "配送中");
        map.put(3, "已送达");
        map.put(4, "已取消");
        return map.getOrDefault(status, "未知");
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "TW" + timestamp + random;
    }

    @GetMapping("/admin/products")
    public Result<List<Map<String, Object>>> getAllProducts(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            List<ShopProduct> products = productMapper.listAll();
            List<Map<String, Object>> result = new ArrayList<>();
            for (ShopProduct p : products) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", p.getId());
                item.put("name", p.getName());
                item.put("desc", p.getDescription());
                item.put("icon", p.getIcon());
                item.put("price", p.getPrice() != null ? p.getPrice().toString() : "0.00");
                item.put("status", p.getStatus());
                item.put("restaurantId", p.getRestaurantId());
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取商品失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @PostMapping("/admin/product")
    public Result addProduct(
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            String name = (String) request.get("name");
            String description = (String) request.get("description");
            BigDecimal price = new BigDecimal(request.get("price").toString());
            String icon = (String) request.get("icon");
            Long restaurantId = ((Number) request.get("restaurantId")).longValue();

            ShopProduct product = new ShopProduct();
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setIcon(icon);
            product.setRestaurantId(restaurantId);
            product.setStatus(1);
            product.setCreateTime(LocalDateTime.now());

            productMapper.insert(product);

            logger.info("管理员添加商品：{}", name);
            return Result.success("添加成功");
        } catch (Exception e) {
            logger.error("添加商品失败: {}", e.getMessage());
            return Result.error("添加失败");
        }
    }

    @PostMapping("/admin/product/{id}")
    public Result updateProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            String name = (String) request.get("name");
            String description = (String) request.get("description");
            BigDecimal price = new BigDecimal(request.get("price").toString());
            String icon = (String) request.get("icon");
            Long restaurantId = ((Number) request.get("restaurantId")).longValue();

            ShopProduct product = new ShopProduct();
            product.setId(id);
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setIcon(icon);
            product.setRestaurantId(restaurantId);

            productMapper.update(product);

            logger.info("管理员更新商品：{}", id);
            return Result.success("更新成功");
        } catch (Exception e) {
            logger.error("更新商品失败: {}", e.getMessage());
            return Result.error("更新失败");
        }
    }

    @PostMapping("/admin/product/{id}/status")
    public Result updateProductStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            Integer status = (Integer) request.get("status");
            productMapper.updateStatus(id, status);

            logger.info("管理员更新商品状态：{}，状态：{}", id, status);
            return Result.success("操作成功");
        } catch (Exception e) {
            logger.error("更新商品状态失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @DeleteMapping("/admin/product/{id}")
    public Result deleteProduct(
            @PathVariable Long id,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            productMapper.deleteById(id);

            logger.info("管理员删除商品：{}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除商品失败: {}", e.getMessage());
            return Result.error("删除失败");
        }
    }
}