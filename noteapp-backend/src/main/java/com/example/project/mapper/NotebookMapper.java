package com.example.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.project.entity.Notebook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;


@Mapper
public interface NotebookMapper extends BaseMapper<Notebook> {
    // 关键：添加 @Select 注解，写查询SQL（匹配你的表结构）
    @Select("SELECT id, user_id, title, content, is_delete, create_time, update_time " +
            "FROM notebook " +
            "WHERE user_id = #{userId} AND is_delete = 0") // is_delete=0 查未删除的笔记
    List<Notebook> selectValidNotesByUserId(Long userId); // 方法名和SQL参数对应
}