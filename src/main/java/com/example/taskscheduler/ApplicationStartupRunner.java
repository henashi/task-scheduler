package com.example.taskscheduler;

import com.example.taskscheduler.service.HealthCheckService;
import com.example.taskscheduler.service.MetricsCollectorService;
import com.example.taskscheduler.service.ScheduledTaskService;
import com.example.taskscheduler.service.TaskExecutionMonitor;
import com.example.taskscheduler.service.TaskReportFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动后执行初始化任务。
 */
@Component
public class ApplicationStartupRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ApplicationStartupRunner.class);

    private final MetricsCollectorService metricsCollector;
    private final ScheduledTaskService scheduledTaskService;
    private final TaskExecutionMonitor taskExecutionMonitor;
    private final HealthCheckService healthCheckService;
    private final TaskReportFormatter taskReportFormatter;

    public ApplicationStartupRunner(MetricsCollectorService metricsCollector,
                                    ScheduledTaskService scheduledTaskService,
                                    TaskExecutionMonitor taskExecutionMonitor,
                                    HealthCheckService healthCheckService,
                                    TaskReportFormatter taskReportFormatter) {
        this.metricsCollector = metricsCollector;
        this.scheduledTaskService = scheduledTaskService;
        this.taskExecutionMonitor = taskExecutionMonitor;
        this.healthCheckService = healthCheckService;
        this.taskReportFormatter = taskReportFormatter;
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
        log.info("  - Health check: every 45 seconds");
        log.info("  - Data cleanup: every 60 seconds");
        log.info("========================================");

        // 启动时立即执行一次指标收集
        metricsCollector.collectMetrics();
        log.info("Initial metrics collection completed");

        // 执行启动健康检查
        performStartupHealthCheck();

        // 注册默认监听器
        registerDefaultListener();

        log.info("Application initialization completed successfully");
    }

    /**
     * 执行启动时的健康检查
     */
    private void performStartupHealthCheck() {
        log.info("=== Running startup health check ===");
        List<HealthCheckService.HealthCheckResult> results = healthCheckService.performHealthCheck();

        boolean allHealthy = true;
        for (HealthCheckService.HealthCheckResult result : results) {
            log.info("  {}", result);
            if (!result.healthy()) {
                allHealthy = false;
            }
        }

        if (allHealthy) {
            log.info("All health checks passed");
        } else {
            log.warn("Some health checks reported warnings");
        }
        log.info("=== Startup health check completed ===");
    }

    /**
     * 注册默认的任务执行监听器
     */
    private void registerDefaultListener() {
        taskExecutionMonitor.addListener(new com.example.taskscheduler.event.TaskExecutionListener() {
            @Override
            public void onTaskStarted(com.example.taskscheduler.event.TaskExecutionEvent event) {
                log.debug("Task started: {}", event.getTaskName());
            }

            @Override
            public void onTaskCompleted(com.example.taskscheduler.event.TaskExecutionEvent event) {
                log.debug("Task completed: {} (duration: {}ms)", event.getTaskName(), event.getDurationMs());
            }

            @Override
            public void onTaskFailed(com.example.taskscheduler.event.TaskExecutionEvent event) {
                log.error("Task failed: {} - {}", event.getTaskName(), event.getMessage());
            }
        });
        log.info("Default task execution listener registered");
    }
}
