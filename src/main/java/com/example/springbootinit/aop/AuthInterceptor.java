package com.example.springbootinit.aop;


import com.example.springbootinit.annotation.AuthCheck;
import com.example.springbootinit.exception.BusinessException;
import com.example.springbootinit.exception.ErrorCode;
import com.example.springbootinit.model.entity.User;
import com.example.springbootinit.model.enums.DictUserRole;
import com.example.springbootinit.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;


/**
 * 权限校验 AOP
 */
@Slf4j
@Aspect
@Order(1)
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    /**
     * 执行拦截
     *
     * @param joinPoint
     * @return
     */
    @Around("execution(* com.example.springbootinit.controller..*(..))")
    public Object doInterceptor(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("AOP 权限校验");
        // 1. 获取方法签名和目标方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method targetMethod = signature.getMethod();

        // 2. 获取注解：方法注解优先级 > 类注解
        AuthCheck methodAuthCheck = targetMethod.getAnnotation(AuthCheck.class);
        AuthCheck classAuthCheck = targetMethod.getDeclaringClass().getAnnotation(AuthCheck.class);
        AuthCheck effectiveAuthCheck = methodAuthCheck != null ? methodAuthCheck : classAuthCheck;

        // 3. 执行权限校验（校验不通过会直接抛异常）
        checkAuth(effectiveAuthCheck);

        // 4. 校验通过，执行原方法
        return joinPoint.proceed();
    }

    /**
     * 核心权限校验逻辑（校验不通过直接抛异常）
     */
    private void checkAuth(AuthCheck authCheck) {
        boolean mustLogin = authCheck == null || authCheck.mustLogin();
        DictUserRole mustRoleEnum = authCheck == null ? DictUserRole.ADMIN : authCheck.mustRole();

        // 1. 无需登录，直接放行
        if (!mustLogin) {
            return;
        }

        // 2. 必须登录：获取当前登录用户
        User loginUser = userService.getLoginUser();
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        DictUserRole dictUserRole = DictUserRole.getEnumByValue(loginUser.getUserRole());

        // 3. 管理员直接放行
        if (DictUserRole.ADMIN.equals(dictUserRole)) {
            return;
        }

        // 4. 无需特定角色
        if (mustRoleEnum == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        // 5. 角色校验：匹配用户角色与必须角色
        if (!mustRoleEnum.equals(dictUserRole)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        // 6. 所有校验通过
    }

}

