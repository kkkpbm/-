package com.mycity.task.mapper;

import com.mycity.task.entity.ForumCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ForumCategoryMapper {
    List<ForumCategory> listAll();
}
