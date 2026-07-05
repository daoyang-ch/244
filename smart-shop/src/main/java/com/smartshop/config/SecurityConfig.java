package com.smartshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * 显式声明 DelegatingPasswordEncoder，支持 {noop} 明文密码前缀
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 授权规则
            .authorizeRequests()
                // 静态资源、欢迎页、登录页允许所有人访问
                .antMatchers("/css/**", "/img/**", "/welcome", "/login").permitAll()
                // 商品查看允许所有已登录用户
                .antMatchers("/product/list", "/product/detail").authenticated()
                // 分类管理、商品添加/编辑/删除 仅管理员
                .antMatchers("/category/**", "/product/add", "/product/edit/**",
                             "/product/delete/**", "/product/save", "/product/update")
                    .hasAuthority("ROLE_admin")
                // 其他请求需要登录
                .anyRequest().authenticated()
            .and()
            // 自定义登录页
            .formLogin()
                .loginPage("/login")
                .loginProcessingUrl("/doLogin")
                .defaultSuccessUrl("/index", true)
                .failureUrl("/login?error=true")
                .permitAll()
            .and()
            // 退出登录
            .logout()
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()
            // CSRF 保护（生产环境建议开启，开发环境可关闭）
            .csrf().disable()
            // 允许 iframe 同源加载
            .headers().frameOptions().sameOrigin();
    }
}
