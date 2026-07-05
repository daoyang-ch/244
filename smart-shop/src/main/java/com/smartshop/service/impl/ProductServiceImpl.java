package com.smartshop.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.smartshop.entity.Product;
import com.smartshop.mapper.ProductMapper;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_LIST_PREFIX = "product:list:";

    @Override
    public PageInfo<Product> findAll(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findAllWithCategory();
        return new PageInfo<>(list);
    }

    @Override
    public PageInfo<Product> search(Integer catId, String keyword, Double minPrice, Double maxPrice,
                                     int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.searchProducts(catId, keyword, minPrice, maxPrice);
        return new PageInfo<>(list);
    }

    @Override
    public Product findById(Integer id) {
        return productMapper.findById(id);
    }

    @Override
    public Product findByIdWithCategory(Integer id) {
        return productMapper.findByIdWithCategory(id);
    }

    @Override
    @CacheEvict(value = {"products", "productList"}, allEntries = true)
    public int save(Product product) {
        int result = productMapper.insert(product);
        evictRedisListCache();
        return result;
    }

    @Override
    @CachePut(value = "products", key = "#product.id")
    @CacheEvict(value = "productList", allEntries = true)
    public int update(Product product) {
        int result = productMapper.update(product);
        evictRedisListCache();
        return result;
    }

    @Override
    @CacheEvict(value = {"products", "productList"}, allEntries = true)
    public int deleteById(Integer id) {
        int result = productMapper.deleteById(id);
        evictRedisListCache();
        return result;
    }

    /**
     * 阶段五：声明式缓存 — 根据 ID 查商品（@Cacheable）
     */
    @Override
    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public Product findByIdWithCache(Integer id) {
        System.out.println("[Spring Cache MISS] Loading product id=" + id + " from DB...");
        return productMapper.findByIdWithCategory(id);
    }

    /**
     * 阶段五：Redis 分布式缓存 — 商品列表分页
     */
    @Override
    public PageInfo<Product> findAllWithCache(int pageNum, int pageSize) {
        if (redisTemplate != null) {
            String key = CACHE_LIST_PREFIX + pageNum + ":" + pageSize;
            @SuppressWarnings("unchecked")
            PageInfo<Product> cached = (PageInfo<Product>) redisTemplate.opsForValue().get(key);
            if (cached != null) {
                System.out.println("[Redis Cache HIT] Product List page=" + pageNum);
                return cached;
            }
            System.out.println("[Redis Cache MISS] Loading product list from DB...");
        }

        PageInfo<Product> pageInfo = findAll(pageNum, pageSize);

        if (redisTemplate != null) {
            String key = CACHE_LIST_PREFIX + pageNum + ":" + pageSize;
            redisTemplate.opsForValue().set(key, pageInfo, 10, TimeUnit.MINUTES);
            System.out.println("[Redis Cache SET] Product List page=" + pageNum + " written to Redis");
        }
        return pageInfo;
    }

    private void evictRedisListCache() {
        if (redisTemplate != null) {
            redisTemplate.delete(redisTemplate.keys(CACHE_LIST_PREFIX + "*"));
            System.out.println("[Redis Cache EVICT] Product List cleared");
        }
    }
}
