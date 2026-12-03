package com.zero.admin.base.core.config;

import cn.hutool.core.util.ArrayUtil;
import com.zero.admin.base.core.exception.ServiceException;
import com.zero.admin.base.core.utils.SpringUtils;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;

import java.util.Arrays;
import java.util.concurrent.Executor;

/**
 * 异步配置
 * <p>
 * 如果未使用虚拟线程则生效。
 * {@link AsyncConfigurer} 以独立 Bean 提供，避免 {@code @AutoConfiguration} 类直接实现接口，
 * 从而在 BeanPostProcessor 注册阶段过早拉起 Shiro SecurityManager 等依赖链。
 *
 * @author Akai
 */
@AutoConfiguration
@AutoConfigureBefore(TaskExecutionAutoConfiguration.class)
public class AsyncConfig {

    @Bean
    public AsyncConfigurer asyncConfigurer() {
        return new AsyncConfigurer() {
            /**
             * 自定义 @Async 注解使用系统线程池
             */
            @Override
            public Executor getAsyncExecutor() {
                if (SpringUtils.isVirtual()) {
                    return new VirtualThreadTaskExecutor("async-");
                }
                return SpringUtils.getBean("scheduledExecutorService");
            }

            /**
             * 异步执行异常处理
             */
            @Override
            public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
                return (throwable, method, objects) -> {
                    throwable.printStackTrace();
                    StringBuilder sb = new StringBuilder();
                    sb.append("Exception message - ").append(throwable.getMessage())
                        .append(", Method name - ").append(method.getName());
                    if (ArrayUtil.isNotEmpty(objects)) {
                        sb.append(", Parameter value - ").append(Arrays.toString(objects));
                    }
                    throw new ServiceException(sb.toString());
                };
            }
        };
    }

}
