package com.mycity.task.mapper;

import com.mycity.task.entity.SignRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SignRecordMapper {
    
    SignRecord getByUserIdAndDate(@Param("userId") Long userId, @Param("signDate") LocalDate signDate);
    
    SignRecord getLatestByUserId(@Param("userId") Long userId);
    
    int insert(SignRecord record);
    
    List<SignRecord> getListByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
}