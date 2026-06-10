package com.mycity.task.controller;

import com.mycity.task.entity.MsgDTO;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import com.alibaba.fastjson.JSON;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/ws/{userId}")
public class ChatWebSocketController {

    public static final Map<Long, Session> USER_SESSION = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        // 从查询参数获取token并验证
        String token = session.getRequestParameterMap().get("token") != null
                ? session.getRequestParameterMap().get("token").get(0) : null;
        if (token == null || !JwtUtil.validateToken(token)) {
            try { session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "未授权")); } catch (Exception ignored) {}
            log.warn("WebSocket连接被拒：无效token, userId={}", userId);
            return;
        }

        // 验证token中的userId与路径参数一致
        try {
            Claims claims = JwtUtil.parseToken(token);
            Integer tokenUserId = (Integer) claims.get("userId");
            if (tokenUserId == null || !tokenUserId.equals(userId.intValue())) {
                try { session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "用户不匹配")); } catch (Exception ignored) {}
                log.warn("WebSocket连接被拒：userId不匹配, path={}, token={}", userId, tokenUserId);
                return;
            }
        } catch (Exception e) {
            try { session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Token无效")); } catch (Exception ignored) {}
            return;
        }

        USER_SESSION.put(userId, session);
        log.info("用户{}连接成功，当前在线：{}", userId, USER_SESSION.size());
    }

    @OnMessage
    public void onMessage(String message, @PathParam("userId") Long fromUid) {
        try {
            MsgDTO msg = JSON.parseObject(message, MsgDTO.class);
            if (msg.getToUid() == null) return;

            // 注入真实发送者ID（防止消息伪造fromUid）
            msg.setToUid(msg.getToUid()); // 保持原目标
            // 用连接时的userId作为fromUid重建消息，再发送
            Map<String, Object> safeMsg = new java.util.HashMap<>();
            safeMsg.put("fromUid", fromUid);
            safeMsg.put("toUid", msg.getToUid());
            safeMsg.put("content", msg.getContent());

            Long toUid = msg.getToUid();
            Session session = USER_SESSION.get(toUid);
            if (session != null && session.isOpen()) {
                session.getBasicRemote().sendText(JSON.toJSONString(safeMsg));
            }
        } catch (Exception e) {
            log.error("消息处理失败", e);
        }
    }

    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        USER_SESSION.remove(userId);
        log.info("用户{}断开连接", userId);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket异常: {}", error.getMessage());
    }
}
