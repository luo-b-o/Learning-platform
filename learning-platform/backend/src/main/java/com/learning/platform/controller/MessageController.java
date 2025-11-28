package com.learning.platform.controller;

import com.learning.platform.model.Course;
import com.learning.platform.model.Message;
import com.learning.platform.model.User;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.CourseService;
import com.learning.platform.service.MessageService;
import com.learning.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    /**
     * 发送站内消息（老师/学生互发）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<?> sendMessage(@AuthenticationPrincipal UserPrincipal currentUser,
                                         @RequestBody Map<String, Object> body) {
        Long receiverId = body.get("receiverId") == null ? null : Long.valueOf(body.get("receiverId").toString());
        Long courseId = body.get("courseId") == null ? null : Long.valueOf(body.get("courseId").toString());
        String content = (String) body.get("content");
        if (receiverId == null || content == null || content.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("receiverId 和 content 不能为空");
        }
        Message message = new Message();
        message.setSenderId(currentUser.getId());
        message.setReceiverId(receiverId);
        message.setCourseId(courseId);
        message.setContent(content.trim());
        Message saved = messageService.sendMessage(message);
        return ResponseEntity.ok(saved);
    }

    /**
     * 当前用户收到的消息列表（收件箱），可按课程过滤，可限制条数
     */
    @GetMapping("/inbox")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getInbox(@AuthenticationPrincipal UserPrincipal currentUser,
                                                              @RequestParam(value = "courseId", required = false) Long courseId,
                                                              @RequestParam(value = "size", required = false) Integer size) {
        if (size == null || size <= 0) {
            size = 20;
        }
        List<Message> list = messageService.getInbox(currentUser.getId(), courseId, size);

        // 批量查询用户和课程信息，组装展示用字段
        Map<Long, User> userCache = new HashMap<>();
        Map<Long, Course> courseCache = new HashMap<>();

        List<Map<String, Object>> result = list.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("content", m.getContent());
            map.put("courseId", m.getCourseId());
            map.put("createTime", m.getCreateTime());

            Long senderId = m.getSenderId();
            if (senderId != null) {
                User u = userCache.computeIfAbsent(senderId, id -> userService.getUserById(id));
                if (u != null) {
                    map.put("senderId", u.getId());
                    map.put("senderName", u.getUsername());
                    map.put("senderAvatar", u.getAvatar());
                }
            }

            Long cId = m.getCourseId();
            if (cId != null) {
                Course c = courseCache.computeIfAbsent(cId, id -> courseService.getCourseById(id));
                if (c != null) {
                    map.put("courseName", c.getName());
                }
            }

            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * 会话列表：按（对方用户 + 课程）分组，返回最近一条消息和未读数
     */
    @GetMapping("/conversations")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getConversations(@AuthenticationPrincipal UserPrincipal currentUser,
                                                                      @RequestParam(value = "courseId", required = false) Long courseId,
                                                                      @RequestParam(value = "size", required = false) Integer size) {
        if (size == null || size <= 0) {
            size = 200; // 拉一批消息在内存分组
        }
        Long userId = currentUser.getId();
        List<Message> list = messageService.getUserMessages(userId, courseId, size);

        Map<Long, User> userCache = new HashMap<>();
        Map<Long, Course> courseCache = new HashMap<>();

        // key: otherUserId + "_" + (courseId or 0)
        Map<String, Map<String, Object>> conversationMap = new HashMap<>();

        for (Message m : list) {
            Long otherUserId = Objects.equals(m.getSenderId(), userId) ? m.getReceiverId() : m.getSenderId();
            if (otherUserId == null) {
                continue;
            }
            Long cId = m.getCourseId();
            String key = otherUserId + "_" + (cId == null ? 0L : cId);

            Map<String, Object> conv = conversationMap.get(key);
            if (conv == null) {
                conv = new HashMap<>();
                conv.put("otherUserId", otherUserId);
                conv.put("courseId", cId);
                conv.put("lastContent", m.getContent());
                conv.put("lastTime", m.getCreateTime());
                conv.put("unreadCount", 0);

                // 填充对方用户信息
                User other = userCache.computeIfAbsent(otherUserId, id -> userService.getUserById(id));
                if (other != null) {
                    conv.put("otherUserName", other.getUsername());
                    conv.put("otherUserAvatar", other.getAvatar());
                }

                // 课程信息
                if (cId != null) {
                    Course c = courseCache.computeIfAbsent(cId, id -> courseService.getCourseById(id));
                    if (c != null) {
                        conv.put("courseName", c.getName());
                    }
                }

                conversationMap.put(key, conv);
            }

            // 更新最近一条时间/内容
            Date lastTime = (Date) conv.get("lastTime");
            if (lastTime == null || m.getCreateTime().after(lastTime)) {
                conv.put("lastTime", m.getCreateTime());
                conv.put("lastContent", m.getContent());
            }

            // 统计未读数（对当前用户来说，未读且 receiver = 当前用户）
            if (m.getReceiverId() != null
                    && Objects.equals(m.getReceiverId(), userId)
                    && (m.getIsRead() == null || m.getIsRead() == 0)) {
                int unread = (int) conv.getOrDefault("unreadCount", 0);
                conv.put("unreadCount", unread + 1);
            }
        }

        List<Map<String, Object>> result = conversationMap.values().stream()
                .sorted((a, b) -> {
                    Date ta = (Date) a.get("lastTime");
                    Date tb = (Date) b.get("lastTime");
                    if (ta == null || tb == null) {
                        return 0;
                    }
                    return tb.compareTo(ta); // 倒序
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * 会话详情：当前用户与某个对方用户在指定课程下的消息记录
     */
    @GetMapping("/conversation")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getConversation(@AuthenticationPrincipal UserPrincipal currentUser,
                                                                     @RequestParam("otherUserId") Long otherUserId,
                                                                     @RequestParam(value = "courseId", required = false) Long courseId,
                                                                     @RequestParam(value = "page", required = false) Integer page,
                                                                     @RequestParam(value = "size", required = false) Integer size) {
        Long userId = currentUser.getId();
        List<Message> messages = messageService.getConversationMessages(userId, otherUserId, courseId, page, size);

        // 进入会话后标记为已读
        messageService.markConversationRead(userId, otherUserId, courseId);

        Map<Long, User> userCache = new HashMap<>();
        List<Map<String, Object>> result = messages.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("content", m.getContent());
            map.put("createTime", m.getCreateTime());
            map.put("senderId", m.getSenderId());
            map.put("receiverId", m.getReceiverId());
            map.put("isRead", m.getIsRead());

            Long senderId = m.getSenderId();
            if (senderId != null) {
                User u = userCache.computeIfAbsent(senderId, id -> userService.getUserById(id));
                if (u != null) {
                    map.put("senderName", u.getUsername());
                    map.put("senderAvatar", u.getAvatar());
                }
            }
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}
