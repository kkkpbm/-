package com.mycity.task.controller;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.User;
import com.mycity.task.service.EmailService;
import com.mycity.task.service.UserService;
import com.mycity.task.untils.JwtUtil;
import com.mycity.task.untils.PasswordUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // ==================== 邮箱验证码 ====================

    @PostMapping("/send-code")
    public Result sendCode(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.error("邮箱不能为空");
        }
        email = email.trim();

        if (!Pattern.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$", email)) {
            return Result.error("邮箱格式不正确");
        }

        if (userService.existsByEmail(email)) {
            return Result.error("该邮箱已被注册");
        }

        // 发送频率限制：同一邮箱60秒内只能发一次
        String rateLimitKey = "email:rate:" + email;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateLimitKey))) {
            return Result.error("发送过于频繁，请60秒后再试");
        }

        try {
            emailService.sendVerificationCode(email);
            redisTemplate.opsForValue().set(rateLimitKey, "1", 60, TimeUnit.SECONDS);
            return Result.success("验证码已发送");
        } catch (Exception e) {
            logger.error("发送验证码失败: {}", e.getMessage());
            return Result.error("邮件发送失败，请稍后重试");
        }
    }

    // ==================== 注册 ====================

    @PostMapping("/regis")
    public Result regis(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            String password = (String) body.get("password");
            String nickname = (String) body.get("nickname");
            String phone = (String) body.get("phone");
            String email = (String) body.get("email");
            String code = (String) body.get("code");

            if (email == null || email.trim().isEmpty()) return Result.error("邮箱不能为空");
            email = email.trim();

            if (code == null || code.trim().isEmpty()) return Result.error("验证码不能为空");
            if (!emailService.verifyCode(email, code.trim())) return Result.error("验证码错误或已过期");

            if (username == null || username.trim().isEmpty()) return Result.error("用户名为空");
            username = username.trim();
            if (username.length() < 3 || username.length() > 20) return Result.error("用户名长度必须在3-20个字符之间");
            if (!Pattern.matches("^[a-zA-Z0-9_]+$", username)) return Result.error("用户名只能包含字母、数字和下划线");

            if (password == null || password.isEmpty()) return Result.error("密码不能为空");
            if (password.length() < 6 || password.length() > 20) return Result.error("密码长度必须在6-20个字符之间");
            boolean hasUpper = false, hasLower = false, hasNumber = false;
            for (char c : password.toCharArray()) {
                if (Character.isUpperCase(c)) hasUpper = true;
                if (Character.isLowerCase(c)) hasLower = true;
                if (Character.isDigit(c)) hasNumber = true;
            }
            if (!hasUpper || !hasLower || !hasNumber) return Result.error("密码必须包含大小写字母和数字");

            if (phone != null && !phone.isEmpty()) {
                if (!Pattern.matches("^1[3-9]\\d{9}$", phone)) return Result.error("手机号格式不正确");
                if (userService.existsByPhone(phone)) return Result.error("手机号已被注册");
            } else {
                phone = "";
            }

            if (userService.existsByEmail(email)) return Result.error("该邮箱已被注册");
            if (userService.existsByUsername(username)) return Result.error("用户名已存在");

            User user = new User();
            user.setUsername(username);
            user.setPassword(PasswordUtil.encrypt(password));
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole(0);
            user.setScore(0);
            user.setCreateTime(LocalDateTime.now());
            user.setNickname(nickname != null && !nickname.trim().isEmpty() ? nickname.trim() : username);

            userService.save(user);
            emailService.clearCode(email);

            logger.info("用户注册成功: username={}", username);
            return Result.success("注册成功");
        } catch (Exception e) {
            logger.error("注册失败: {}", e.getMessage(), e);
            return Result.error("注册失败，请稍后重试");
        }
    }

    // ==================== 登录（带限流） ====================

    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        if (user == null) return Result.error("用户信息为空");
        if (user.getUsername() == null || user.getUsername().isEmpty()) return Result.error("用户名为空");
        if (user.getPassword() == null || user.getPassword().isEmpty()) return Result.error("密码为空");

        // 登录频率限制：同一IP+用户名 5分钟内最多5次失败
        String rateKey = "login:fail:" + user.getUsername();
        String failCount = redisTemplate.opsForValue().get(rateKey);
        if (failCount != null && Integer.parseInt(failCount) >= 5) {
            return Result.error("登录失败次数过多，请15分钟后再试");
        }

        User existingUser = userService.findByUsername(user.getUsername());
        if (existingUser == null) {
            incrementLoginFail(rateKey);
            return Result.error("用户名或密码错误");
        }

        if (!PasswordUtil.matches(user.getPassword(), existingUser.getPassword())) {
            incrementLoginFail(rateKey);
            return Result.error("用户名或密码错误");
        }

        // 登录成功，清除失败计数
        redisTemplate.delete(rateKey);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", existingUser.getId());
        claims.put("username", existingUser.getUsername());
        claims.put("role", existingUser.getRole());
        String token = JwtUtil.createToken(claims);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", existingUser);
        return Result.success(data);
    }

    private void incrementLoginFail(String rateKey) {
        String count = redisTemplate.opsForValue().get(rateKey);
        int fails = count == null ? 1 : Integer.parseInt(count) + 1;
        long ttl = redisTemplate.getExpire(rateKey, TimeUnit.SECONDS);
        if (ttl <= 0) ttl = 900; // 15分钟
        redisTemplate.opsForValue().set(rateKey, String.valueOf(fails), ttl, TimeUnit.SECONDS);
    }

    // ==================== 找回密码 ====================

    @PostMapping("/forgot-password")
    public Result forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) return Result.error("请输入注册邮箱");
        email = email.trim();

        User user = userService.findByEmail(email);
        if (user == null) return Result.error("该邮箱未注册");

        // 发送频率限制：60秒一次
        String rateKey = "pwd:rate:" + email;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            return Result.error("发送过于频繁，请60秒后再试");
        }

        try {
            emailService.sendVerificationCode(email);
            redisTemplate.opsForValue().set(rateKey, "1", 60, TimeUnit.SECONDS);
            return Result.success("验证码已发送至注册邮箱");
        } catch (Exception e) {
            logger.error("发送找回密码验证码失败: {}", e.getMessage());
            return Result.error("邮件发送失败，请稍后重试");
        }
    }

    @PostMapping("/reset-password")
    public Result resetPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String code = body.get("code");
        String newPassword = body.get("newPassword");

        if (email == null || email.trim().isEmpty()) return Result.error("邮箱不能为空");
        if (code == null || code.trim().isEmpty()) return Result.error("验证码不能为空");
        if (newPassword == null || newPassword.isEmpty()) return Result.error("新密码不能为空");
        if (newPassword.length() < 6 || newPassword.length() > 20) return Result.error("密码长度6-20位");

        boolean hasUpper = false, hasLower = false, hasNumber = false;
        for (char c : newPassword.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasNumber = true;
        }
        if (!hasUpper || !hasLower || !hasNumber) return Result.error("密码必须包含大小写字母和数字");

        if (!emailService.verifyCode(email, code.trim())) return Result.error("验证码错误或已过期");

        User user = userService.findByEmail(email.trim());
        if (user == null) return Result.error("用户不存在");

        user.setPassword(PasswordUtil.encrypt(newPassword));
        userService.updateById(user);
        emailService.clearCode(email.trim());

        logger.info("用户 {} 密码重置成功", email);
        return Result.success("密码重置成功");
    }

    // ==================== 用户信息 ====================

    @GetMapping("/info")
    public Result info(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            User user = userService.getById(userId);
            if (user == null) return Result.error("用户不存在");

            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("nickname", user.getNickname());
            data.put("avatar", user.getAvatar());
            data.put("score", user.getScore());
            return Result.success(data);
        } catch (Exception e) {
            logger.error("Token解析错误: {}", e.getMessage());
            return Result.error("token无效或已过期");
        }
    }

    @PostMapping("/update")
    public Result update(@RequestBody User user, @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            User existingUser = userService.getById(userId);
            if (existingUser == null) return Result.error("用户不存在");

            if (user.getNickname() != null && !user.getNickname().isEmpty())
                existingUser.setNickname(user.getNickname());
            if (user.getPassword() != null && !user.getPassword().isEmpty())
                existingUser.setPassword(PasswordUtil.encrypt(user.getPassword()));
            if (user.getAvatar() != null)
                existingUser.setAvatar(user.getAvatar());
            if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                if (!Pattern.matches("^1[3-9]\\d{9}$", user.getPhone()))
                    return Result.error("手机号格式不正确");
                existingUser.setPhone(user.getPhone());
            }

            userService.updateById(existingUser);

            Map<String, Object> data = new HashMap<>();
            data.put("id", existingUser.getId());
            data.put("username", existingUser.getUsername());
            data.put("nickname", existingUser.getNickname());
            data.put("avatar", existingUser.getAvatar());
            return Result.success(data);
        } catch (Exception e) {
            logger.error("Update error: {}", e.getMessage());
            return Result.error("更新失败");
        }
    }

    // ==================== 头像上传（加强校验） ====================

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif"
    );
    private static final long MAX_FILE_SIZE = 7* 1024 * 1024; // 2MB

    @PostMapping("/upload/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file,
                               @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            if (file == null || file.isEmpty()) return Result.error("请选择要上传的图片");

            // Content-Type 校验
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                return Result.error("只支持jpg、png、gif格式的图片");
            }

            // 文件大小校验
            if (file.getSize() > MAX_FILE_SIZE) return Result.error("图片大小不能超过2MB");

            // 扩展名校验
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.matches("(?i).*\\.(jpg|jpeg|png|gif)$"))
                return Result.error("只支持jpg、jpeg、png、gif格式的图片");

            // 上传频率限制：每用户60秒只能上传一次
            String rateKey = "upload:rate:" + userId;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
                return Result.error("上传过于频繁，请稍后再试");
            }

            String userDir = System.getProperty("user.dir");
            String uploadDir = userDir + File.separator + "uploads" + File.separator + "avatars" + File.separator;
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID().toString() + extension;
            file.transferTo(new File(uploadDir + newFilename));

            User existingUser = userService.getById(userId);
            if (existingUser == null) return Result.error("用户不存在");

            String avatarUrl = "/api/uploads/avatars/" + newFilename;
            existingUser.setAvatar(avatarUrl);
            userService.updateById(existingUser);

            redisTemplate.opsForValue().set(rateKey, "1", 60, TimeUnit.SECONDS);

            Map<String, Object> data = new HashMap<>();
            data.put("avatar", avatarUrl);
            return Result.success(data);
        } catch (IOException e) {
            logger.error("头像上传失败: {}", e.getMessage());
            return Result.error("上传失败，请重试");
        } catch (Exception e) {
            logger.error("头像上传异常: {}", e.getMessage());
            return Result.error("上传失败");
        }
    }

    // ==================== 管理员接口 ====================

    /**
     * 校验管理员权限
     */
    private boolean isAdmin(String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            return role != null && role == 1;
        } catch (Exception e) {
            return false;
        }
    }

    private Long getLoginUserId(String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            return userIdInt != null ? userIdInt.longValue() : null;
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/admin/users/list")
    public Result getAllUsers(@RequestHeader("Authorization") String tokenHeader) {
        if (!isAdmin(tokenHeader)) return Result.error("权限不足");
        try {
            List<User> allUserList = userService.selectAllUser();
            List<Map<String,Object>> userDataList = new ArrayList<>();
            for (User user : allUserList) {
                Map<String,Object> map = new HashMap<>();
                map.put("id", user.getId());
                map.put("username", user.getUsername());
                map.put("nickname", user.getNickname() == null ? "" : user.getNickname());
                map.put("avatar", user.getAvatar() == null ? "" : user.getAvatar());
                map.put("score", user.getScore() == null ? 0 : user.getScore());
                map.put("role", user.getRole() == null ? 0 : user.getRole());
                map.put("phone", user.getPhone() == null ? "" : user.getPhone());
                map.put("email", user.getEmail() == null ? "" : user.getEmail());
                map.put("createTime", user.getCreateTime() == null ? "" : user.getCreateTime());
                userDataList.add(map);
            }
            Map<String,Object> data = new HashMap<>();
            data.put("total", allUserList.size());
            data.put("list", userDataList);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("获取全部用户失败：{}", e.getMessage(), e);
            return Result.error("获取失败");
        }
    }

    @DeleteMapping("/{userId}")
    public Result deleteUser(@PathVariable Long userId,
                             @RequestHeader("Authorization") String tokenHeader) {
        if (!isAdmin(tokenHeader)) return Result.error("权限不足");
        try {
            userService.deleteById(userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除用户失败: {}", e.getMessage());
            return Result.error("删除失败");
        }
    }

    @GetMapping("/admin/statistics")
    public Result statistics(@RequestHeader("Authorization") String tokenHeader) {
        if (!isAdmin(tokenHeader)) return Result.error("权限不足");
        try {
            Map<String, Object> stats = userService.getStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            logger.error("获取统计数据失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }
}
