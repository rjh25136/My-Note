package com.example.project.controller;

import com.example.project.common.Result;
import com.example.project.service.DeepseekService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/chat")
@Tag(name = "AI交互", description = "笔记总结、智能问答接口")
public class ChatController {

    private final DeepseekService deepseekService;

    public ChatController(DeepseekService deepseekService) {
        this.deepseekService = deepseekService;
    }

    @PostMapping("/summarize")
    @Operation(summary = "总结笔记")
    public Result<String> summarizeNote(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.fail(400, "笔记内容不能为空");
        }
        return Result.success(deepseekService.summarizeNote(content));
    }

    @PostMapping("/ask")
    @Operation(summary = "智能问答")
    public Result<String> askQuestion(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String context = request.get("context");
        if (question == null || question.trim().isEmpty()) {
            return Result.fail(400, "问题不能为空");
        }
        if (context == null || context.trim().isEmpty()) {
            return Result.fail(400, "笔记上下文不能为空");
        }
        return Result.success(deepseekService.askQuestion(question, context));
    }
}