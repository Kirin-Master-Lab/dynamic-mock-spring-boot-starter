package com.gear.infra.dynamicmock.aspect;

import com.gear.infra.dynamicmock.annotation.DynamicMock;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import java.lang.reflect.Method;

/**
 * 动态 Mock 切面处理器
 */
@Aspect
public class DynamicMockAspect {

    private static final Logger log = LoggerFactory.getLogger(DynamicMockAspect.class);

    private final Environment environment;
    private final ApplicationContext applicationContext;

    public DynamicMockAspect(Environment environment, ApplicationContext applicationContext) {
        this.environment = environment;
        this.applicationContext = applicationContext;
    }

    @Around("@within(dynamicMock)")
    public Object aroundAdvice(ProceedingJoinPoint joinPoint, DynamicMock dynamicMock) throws Throwable {
        String configKey = dynamicMock.configKey();
        boolean isRealEnable = environment.getProperty(configKey, Boolean.class, dynamicMock.defaultReal());

        // 走真实逻辑
        if (isRealEnable) {
            return joinPoint.proceed();
        }

        // 走 Mock 逻辑
        Class<?> mockClass = dynamicMock.mockClass();
        Object mockBean = applicationContext.getBean(mockClass);

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        log.debug("动态Mock生效，拦截目标方法: {}，路由至 Mock 类: {}", method.getName(), mockClass.getSimpleName());

        // 执行 Mock Bean 中的同名同参方法
        Method mockMethod = mockBean.getClass().getMethod(method.getName(), method.getParameterTypes());
        return mockMethod.invoke(mockBean, joinPoint.getArgs());
    }
}
