package com.example.project.service.impl;

import com.example.project.common.ex.BusinessException;
import com.example.project.config.DeepseekConfig;
import com.example.project.service.DeepseekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeepseekServiceImpl implements DeepseekService {

    private final WebClient webClient;
    private final DeepseekConfig config;
    private final ObjectMapper objectMapper;

    public DeepseekServiceImpl(DeepseekConfig config, ObjectMapper objectMapper) {
        this.config = config;
        this.objectMapper = objectMapper;
        // 初始化WebClient
        this.webClient = WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Authorization", "Bearer " + config.getApiKey())
                .build();
    }

    @Override
    public String summarizeNote(String content) {
        String prompt = "总结笔记（200字内）：" + content;
        return callApi(prompt);
    }

    @Override
    public String askQuestion(String question, String context) {
        String prompt = "基于我提供的内容回答，下面是我提供的内容：" + context + "问题：" + question;
        return callApi(prompt);
    }

    // 调用大模型API
    private String callApi(String prompt) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", config.getModel());

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> msg = new HashMap<>();
            msg.put("role", "user");
            msg.put("content", prompt);
            messages.add(msg);

            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 512);

            // 发送请求并获取响应
            String res = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 解析响应
            JsonNode node = objectMapper.readTree(res);
            return node.get("choices").get(0).get("message").get("content").asText();

        } catch (Exception e) {
            // 修复：补充错误码（如500），参数类型匹配 BusinessException(int code, String message)
            throw new BusinessException(500, "大模型调用失败：" + e.getMessage());
        }
    }
}
