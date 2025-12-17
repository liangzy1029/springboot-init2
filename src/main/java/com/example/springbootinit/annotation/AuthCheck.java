package com.example.springbootinit.annotation;

import com.example.springbootinit.model.enums.DictUserRole;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthCheck {

    /**
     * 必须有某个角色
     */
    DictUserRole mustRole() default DictUserRole.USER;

    /**
     * 是否必须登录
     */
    boolean mustLogin() default true;

}

