package com.example.taskscheduler;

import com.example.taskscheduler.service.MetricsCollectorService;
import com.example.taskscheduler.service.ScheduledTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动后执行初始化任务。
 */
@Component
public class ApplicationStartupRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ApplicationStartupRunner.class);

    private final MetricsCollectorService metricsCollector;
    private final ScheduledTaskService scheduledTaskService;

    public ApplicationStartupRunner(MetricsCollectorService metricsCollector, 
                                    ScheduledTaskService scheduledTaskService) {
        this.metricsCollector = metricsCollector;
        this.scheduledTaskService = scheduledTaskService;
    }

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("Task Scheduler Application Started");
        log.info("========================================");
        log.info("Scheduled tasks are now running:");
        log.info("  - Metrics collection: every 10 seconds");
        log.info("  - Business data processing: every 15 seconds");
        log.info("  - Report generation: every 30 seconds");
        log.info("  - Data cleanup: every 60 seconds");
        log.info("========================================");

        // 启动时立即执行一次指标收集
        metricsCollector.collectMetrics();
        log.info("Initial metrics collection completed");
    }
}
