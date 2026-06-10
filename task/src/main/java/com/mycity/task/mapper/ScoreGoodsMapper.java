package com.mycity.task.mapper;

import com.mycity.task.entity.ScoreGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ScoreGoodsMapper {
    List<ScoreGoods> listAll();
    ScoreGoods getById(@Param("id") Long id);
    List<ScoreGoods> listAllForAdmin();
    int insert(ScoreGoods goods);
    int update(ScoreGoods goods);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
    int decreaseStock(@Param("id") Long id);
}