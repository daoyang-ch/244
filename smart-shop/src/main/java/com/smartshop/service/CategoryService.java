package com.smartshop.service;

import com.smartshop.entity.Category;
import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    Category findById(Integer id);

    int save(Category category);

    int deleteById(Integer id);

    /** 带缓存：从 Redis 获取或从 DB 加载 */
    List<Category> findAllWithCache();
}
