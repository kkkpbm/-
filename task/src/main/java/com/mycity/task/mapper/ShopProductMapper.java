package com.mycity.task.mapper;

import com.mycity.task.entity.ShopProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShopProductMapper {
    List<ShopProduct> listAll();
    List<ShopProduct> listByRestaurantId(Long restaurantId);
    void insert(ShopProduct product);
    void update(ShopProduct product);
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
    void deleteById(Long id);
}
