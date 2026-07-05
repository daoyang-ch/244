package com.smartshop.entity;

import lombok.Data;

/**
 * 用户表实体
 */
@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    /** 1=可用, 0=不可用 */
    private Integer active;
}
