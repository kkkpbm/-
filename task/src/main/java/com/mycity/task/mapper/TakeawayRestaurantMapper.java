package com.mycity.task.mapper;

import com.mycity.task.entity.TakeawayRestaurant;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TakeawayRestaurantMapper {
    List<TakeawayRestaurant> listAll();
}
