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

import java.lang.reflect.InvocationTargetException;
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
        // configKey 表示 Mock 开关：true 路由至 Mock，false 路由至真实实现。
        // 当配置中心未提供该 key 时，仍由 defaultReal 决定是否执行真实逻辑。
        boolean isMockEnabled = environment.getProperty(configKey, Boolean.class, !dynamicMock.defaultReal());

        // 走真实逻辑
        if (!isMockEnabled) {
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

        /*
          Method.invoke() 有固定规则：被调用方法内部抛出的任何异常——包括运行时异常 CustomException——都会被反射框架包装成 InvocationTargetException 后再抛出
          不然mock抛出来的是 CustomException 会被包装成InvocationTargetException ,全局异常管理 GlobalExceptionHandler 无法当成 CustomException去处理了
         */
        try {
            return mockMethod.invoke(mockBean, joinPoint.getArgs());
        } catch (InvocationTargetException ex) {
            throw ex.getTargetException();
        }
    }
}
