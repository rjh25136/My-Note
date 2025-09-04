package com.example.project.controller;

import com.example.project.common.Result;
import com.example.project.entity.Notebook;
import com.example.project.service.NotebookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notebook")
@Tag(name = "笔记管理", description = "笔记增删改查接口")
public class NotebookController {

    private final NotebookService notebookService;

    public NotebookController(NotebookService notebookService) {
        this.notebookService = notebookService;
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户笔记")
    public Result<List<Notebook>> getNotesByUserId(@PathVariable Long userId) {
        return Result.success(notebookService.getNotesByUserId(userId));
    }

    @PostMapping
    @Operation(summary = "创建笔记")
    public Result<Notebook> createNote(@RequestBody Notebook notebook) {
        return Result.success(notebookService.createNote(notebook));
    }

    @PutMapping
    @Operation(summary = "更新笔记")
    public Result<Notebook> updateNote(@RequestBody Notebook notebook) {
        return Result.success(notebookService.updateNote(notebook));
    }

    @DeleteMapping("/{id}/{userId}")
    @Operation(summary = "删除笔记")
    public Result<Boolean> deleteNote(@PathVariable Long id, @PathVariable Long userId) {
        return Result.success(notebookService.deleteNote(id, userId));
    }

    @GetMapping("/{id}/{userId}")
    @Operation(summary = "查询单条笔记")
    public Result<Notebook> getNoteById(@PathVariable Long id, @PathVariable Long userId) {
        return Result.success(notebookService.getNoteById(id, userId));
    }
}