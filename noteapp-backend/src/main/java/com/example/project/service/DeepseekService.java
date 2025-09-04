package com.example.project.service;

public interface DeepseekService {
    // 总结笔记
    String summarizeNote(String content);
    // 基于笔记上下文问答
    String askQuestion(String question, String context);
}