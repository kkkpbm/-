package com.mycity.task.mapper;

import com.mycity.task.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UpdateMapper {
    void updateById(@Param("exisUser") User exisUser);

}
