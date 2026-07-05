package com.smartshop.service;

import com.smartshop.entity.Product;
import com.github.pagehelper.PageInfo;

public interface ProductService {

    PageInfo<Product> findAll(int pageNum, int pageSize);

    PageInfo<Product> search(Integer catId, String keyword, Double minPrice, Double maxPrice,
                             int pageNum, int pageSize);

    Product findById(Integer id);

    Product findByIdWithCategory(Integer id);

    int save(Product product);

    int update(Product product);

    int deleteById(Integer id);

    /** 带缓存：根据 ID 查询 */
    Product findByIdWithCache(Integer id);

    /** 带 Redis 缓存：获取商品列表（分页） */
    PageInfo<Product> findAllWithCache(int pageNum, int pageSize);
}
