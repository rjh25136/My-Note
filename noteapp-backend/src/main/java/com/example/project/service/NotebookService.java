package com.example.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.project.entity.Notebook;

import java.util.List;

public interface NotebookService extends IService<Notebook> {
    List<Notebook> getNotesByUserId(Long userId);
    Notebook createNote(Notebook notebook);
    Notebook updateNote(Notebook notebook);
    boolean deleteNote(Long id, Long userId);
    Notebook getNoteById(Long id, Long userId);
}