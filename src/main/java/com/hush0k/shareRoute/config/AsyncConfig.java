package com.hush0k.shareRoute.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * After-commit listeners run here. On the request thread the committed transaction still holds its
 * DB connection, so their REQUIRES_NEW transactions would need a second one and can starve the pool.
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    private final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

    public AsyncConfig() {
        // Fewer threads than DB connections, so requests always have some left
        executor.setCorePoolSize(4);
        executor.setThreadNamePrefix("events-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(20);
        executor.initialize();
    }

    @Override
    public Executor getAsyncExecutor() {
        return executor;
    }
}
