package com.smartshop.service.impl;

import com.smartshop.entity.Category;
import com.smartshop.mapper.CategoryMapper;
import com.smartshop.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY = "category:list";

    @Override
    public List<Category> findAll() {
        return categoryMapper.findAll();
    }

    @Override
    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public int save(Category category) {
        int result;
        if (category.getId() != null) {
            result = categoryMapper.update(category);
        } else {
            result = categoryMapper.insert(category);
        }
        // Redis 缓存失效
        evictRedisCache();
        return result;
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public int deleteById(Integer id) {
        int result = categoryMapper.deleteById(id);
        evictRedisCache();
        return result;
    }

    /**
     * 阶段五：Redis 分布式缓存 — 分类列表
     * 优先查 Redis → 没有则查 MySQL 并写入 Redis（1小时过期）
     */
    @Override
    public List<Category> findAllWithCache() {
        if (redisTemplate != null) {
            @SuppressWarnings("unchecked")
            List<Category> cached = (List<Category>) redisTemplate.opsForValue().get(CACHE_KEY);
            if (cached != null) {
                System.out.println("[Redis Cache HIT] Category List");
                return cached;
            }
            System.out.println("[Redis Cache MISS] Loading from DB...");
        }

        List<Category> list = categoryMapper.findAll();

        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(CACHE_KEY, list, 1, TimeUnit.HOURS);
            System.out.println("[Redis Cache SET] Category List written to Redis");
        }
        return list;
    }

    private void evictRedisCache() {
        if (redisTemplate != null) {
            redisTemplate.delete(CACHE_KEY);
            System.out.println("[Redis Cache EVICT] Category List cleared");
        }
    }
}
