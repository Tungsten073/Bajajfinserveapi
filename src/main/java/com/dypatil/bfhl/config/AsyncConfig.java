package com.dypatil.bfhl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async executor configuration for large payload processing (>10,000 records).
 */
@Configuration
public class AsyncConfig {

    @Value("${bfhl.async.core-pool-size:4}")
    private int corePoolSize;

    @Value("${bfhl.async.max-pool-size:16}")
    private int maxPoolSize;

    @Value("${bfhl.async.queue-capacity:500}")
    private int queueCapacity;

    @Bean(name = "bfhlTaskExecutor")
    public Executor bfhlTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("bfhl-async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
