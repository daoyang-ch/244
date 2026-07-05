package com.smartshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面导航控制器
 */
@Controller
public class IndexController {

    /** 主页（iframe 框架） */
    @GetMapping({"/", "/index"})
    public String index() {
        return "Index";
    }

    /** 欢迎页（iframe 内页） */
    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome";
    }

    /** 登录页 */
    @GetMapping("/login")
    public String login() {
        return "Login";
    }
}
