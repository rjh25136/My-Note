package com.example.project.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.project.common.ex.BusinessException;
import com.example.project.entity.Notebook;
import com.example.project.mapper.NotebookMapper;
import com.example.project.service.NotebookService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotebookServiceImpl extends ServiceImpl<NotebookMapper, Notebook> implements NotebookService {

    @Override
    public List<Notebook> getNotesByUserId(Long userId) {
        return baseMapper.selectValidNotesByUserId(userId);
    }

    @Override
    public Notebook createNote(Notebook notebook) {
        notebook.setCreateTime(LocalDateTime.now());
        notebook.setUpdateTime(LocalDateTime.now());
        notebook.setIsDelete(0);
        baseMapper.insert(notebook);
        return notebook;
    }

    @Override
    public Notebook updateNote(Notebook notebook) {
        Notebook exist = baseMapper.selectById(notebook.getId());
        if (exist == null || !exist.getUserId().equals(notebook.getUserId())) {
            throw new BusinessException(403, "无权限修改");
        }
        notebook.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(notebook);
        return notebook;
    }

    @Override
    public boolean deleteNote(Long id, Long userId) {
        Notebook note = baseMapper.selectById(id);
        if (note == null || !note.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权限删除");
        }
        note.setIsDelete(1);
        note.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(note);
        return true;
    }

    @Override
    public Notebook getNoteById(Long id, Long userId) {
        Notebook note = baseMapper.selectById(id);
        if (note == null || note.getIsDelete() == 1 || !note.getUserId().equals(userId)) {
            return null;
        }
        return note;
    }
}