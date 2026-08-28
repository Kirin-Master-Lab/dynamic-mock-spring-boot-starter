package com.gear.infra.dynamicmock.config;


import com.gear.infra.dynamicmock.aspect.DynamicMockAspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * 动态 Mock 自动配置类
 */
@AutoConfiguration
// 提供一个全局应急开关，只要在 application.yml 中配置 dynamic-mock.enabled=false 即可一键关闭整个 Starter 功能, 默认是开的
@ConditionalOnProperty(prefix = "dynamic-mock", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DynamicMockAutoConfiguration {

    @Bean
    public DynamicMockAspect dynamicMockAspect(Environment environment, ApplicationContext applicationContext) {
        return new DynamicMockAspect(environment, applicationContext);
    }
}
