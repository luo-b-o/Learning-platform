package com.learning.platform.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QianwenService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;

    @Value("${deepseek.api-key:}")
    private String apiKey;

    @Value("${deepseek.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;

    public QianwenService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 基于前端传入的对话历史和当前问题，调用通义千问 OpenAI 兼容接口，返回模型回复文本。
     */
    public String chatWithHistory(Object historyObj, String latestMessage) {
        List<Map<String, Object>> historyList = new ArrayList<>();
        if (historyObj instanceof List<?>) {
            for (Object item : (List<?>) historyObj) {
                if (item instanceof Map<?, ?> map) {
                    Map<String, Object> simple = new HashMap<>();
                    Object role = map.get("role");
                    Object content = map.get("content");
                    if (role != null && content != null) {
                        simple.put("role", role.toString());
                        simple.put("content", content.toString());
                        historyList.add(simple);
                    }
                }
            }
        }

        // 如果 latestMessage 还未包含在 history 中，补一条用户消息
        if (latestMessage != null && !latestMessage.isEmpty()) {
            boolean hasLastUser = !historyList.isEmpty()
                    && "user".equals(historyList.get(historyList.size() - 1).get("role"))
                    && latestMessage.equals(historyList.get(historyList.size() - 1).get("content"));
            if (!hasLastUser) {
                Map<String, Object> lastUser = new HashMap<>();
                lastUser.put("role", "user");
                lastUser.put("content", latestMessage);
                historyList.add(lastUser);
            }
        }

        // 组装 OpenAI 兼容模式请求体（当前仅使用纯文本对话）
        Map<String, Object> requestBody = new HashMap<>();
        // 使用 DeepSeek 文本模型 deepseek-chat
        requestBody.put("model", "deepseek-chat");
        requestBody.put("messages", historyList);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.setBearerAuth(apiKey);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            String url = baseUrl + "/chat/completions";
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    JsonNode.class
            );

            JsonNode body = response.getBody();
            if (body == null) {
                return "通义千问未返回内容，请稍后再试。";
            }

            JsonNode choices = body.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode contentNode = choices.get(0).path("message").path("content");
                if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                    return contentNode.asText();
                }
            }

            return "通义千问接口调用成功，但未获取到有效回复。";
        } catch (Exception e) {
            return "调用通义千问接口失败：" + e.getMessage();
        }
    }
}
