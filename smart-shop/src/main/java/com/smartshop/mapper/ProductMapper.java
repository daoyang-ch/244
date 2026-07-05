package com.smartshop.mapper;

import com.smartshop.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    /**
     * 多表联查：商品信息 + 分类名称
     */
    @Select("SELECT p.*, c.name AS cat_name FROM product p " +
            "LEFT JOIN category c ON p.cat_id = c.id " +
            "ORDER BY p.id")
    List<Product> findAllWithCategory();

    @Select("SELECT p.*, c.name AS cat_name FROM product p " +
            "LEFT JOIN category c ON p.cat_id = c.id " +
            "WHERE p.id = #{id}")
    Product findByIdWithCategory(Integer id);

    /**
     * 动态条件查询（在 XML 中实现复杂逻辑）
     */
    List<Product> searchProducts(@Param("catId") Integer catId,
                                  @Param("keyword") String keyword,
                                  @Param("minPrice") Double minPrice,
                                  @Param("maxPrice") Double maxPrice);

    @Insert("INSERT INTO product(name, photo_url, price, descp, release_date, cat_id) " +
            "VALUES(#{name}, #{photoUrl}, #{price}, #{descp}, #{releaseDate}, #{catId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("UPDATE product SET name=#{name}, photo_url=#{photoUrl}, price=#{price}, " +
            "descp=#{descp}, release_date=#{releaseDate}, cat_id=#{catId} WHERE id=#{id}")
    int update(Product product);

    @Delete("DELETE FROM product WHERE id=#{id}")
    int deleteById(Integer id);

    @Select("SELECT * FROM product WHERE id = #{id}")
    Product findById(Integer id);
}
