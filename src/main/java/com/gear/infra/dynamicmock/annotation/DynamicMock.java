package com.gear.infra.dynamicmock.annotation;

import java.lang.annotation.*;

/**
 * 动态 Mock 路由注解
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DynamicMock {

    /**
     * 配置中心(如 Nacos) 中的 Mock 开关 Key。
     * 配置值为 true 时路由至 Mock 实现，为 false 时执行真实实现。
     * 例如: "student.service.mock-enabled"
     */
    String configKey();

    /**
     * 对应的 Mock 实现类的 Class 对象
     */
    Class<?> mockClass();

    /**
     * 默认是否走真实逻辑（当配置中心没有配置该 key 时）
     */
    boolean defaultReal() default true;
}
