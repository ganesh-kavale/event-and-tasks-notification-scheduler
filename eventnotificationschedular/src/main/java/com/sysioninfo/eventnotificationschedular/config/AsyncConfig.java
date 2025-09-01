package com.sysioninfo.eventnotificationschedular.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.binder.jvm.ExecutorServiceMetrics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "emailExecutor")
    public Executor emailExecutor(MeterRegistry registry) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("EmailThread-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

// ✅ For Spring Boot 2.x
//        return ExecutorServiceMetrics.monitor(
//                registry,
//                executor.getThreadPoolExecutor(),
//                "emailExecutor",
//                Tags.of("type", "threadpool")
//        );

        // ✅ For Spring Boot 3.x
        return ExecutorServiceMetrics.monitor(registry, executor.getThreadPoolExecutor(), "emailExecutor");

    }
}
