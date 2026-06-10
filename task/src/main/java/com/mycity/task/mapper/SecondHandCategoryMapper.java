package com.mycity.task.mapper;

import com.mycity.task.entity.SecondHandCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SecondHandCategoryMapper {
    void insert(SecondHandCategory category);
    void update(SecondHandCategory category);
    void deleteById(Integer id);
    SecondHandCategory getById(Integer id);
    List<SecondHandCategory> listAll();
}
