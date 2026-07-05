package com.smartshop.entity;

import lombok.Data;
import java.util.Date;

/**
 * 商品实体
 */
@Data
public class Product {
    private Integer id;
    private String name;
    private String photoUrl;
    private Double price;
    private String descp;
    private Date releaseDate;
    private Integer catId;

    /** 关联的分类名称（用于多表联查） */
    private String catName;
}
