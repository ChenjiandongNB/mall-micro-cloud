package com.example.mall.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.IllegalSQLInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
//  @Configuration 注解用于定义配置类，相当于以前的xml配置文件
@Configuration
public class MyBatisPlusConfig {
    /**
     * 创建自动填充配置类实例
     */
//    @Bean  帮我们去创建对应的bean实例
    @Bean
    public AutoFieldFillHandler autoFieldFillHandler(){
        return new AutoFieldFillHandler();
    }

    /**
     * 自动填充配置类
     */
    class  AutoFieldFillHandler implements MetaObjectHandler {
        @Override
        public void insertFill(MetaObject metaObject) {
            // 自动填充创建时间字段   LocalDateTime.now() YY-MM-ddTHH:mm:ss   == new Date()  YY--MM--dd HH:mm:ss
            strictInsertFill(metaObject,"createTime", LocalDateTime.class, LocalDateTime.now());
            // 自动填充修改时间字段
            strictInsertFill(metaObject,"updateTime", LocalDateTime.class, LocalDateTime.now());
            // 自动填充逻辑删除字段deleted:0未删除
            strictInsertFill(metaObject,"deleted",Integer.class,0);
            // 自动填充状态:0 正常
            strictInsertFill(metaObject,"status",Integer.class,0);
        }

        @Override
        public void updateFill(MetaObject metaObject) {
            // 自动填充修改时间字段
            strictInsertFill(metaObject,"updateTime", LocalDateTime.class, LocalDateTime.now());
        }


    }


    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页拦截器
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        // 添加非法SQL拦截器
        interceptor.addInnerInterceptor(new IllegalSQLInnerInterceptor());
        return interceptor;
    }
}