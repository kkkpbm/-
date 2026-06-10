package com.mycity.task.controller;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.ShopProduct;
import com.mycity.task.mapper.ShopProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class ShopController {

    @Autowired
    private ShopProductMapper productMapper;

    @GetMapping("/shop/product/list")
    public Result<List<Map<String, Object>>> list() {
        List<ShopProduct> list = productMapper.listAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ShopProduct p : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("desc", p.getDescription());
            item.put("icon", p.getIcon());
            item.put("price", p.getPrice() != null ? p.getPrice().doubleValue() : 0);
            result.add(item);
        }
        return Result.success(result);
    }
}
