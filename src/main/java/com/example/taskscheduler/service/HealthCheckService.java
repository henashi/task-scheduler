package com.example.taskscheduler.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadMXBean;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 健康检查服务，用于验证应用各组件的运行状态。
 */
@Service
public class HealthCheckService {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MetricsCollectorService metricsCollector;
    private final ScheduledTaskService scheduledTaskService;

    public HealthCheckService(MetricsCollectorService metricsCollector,
                              ScheduledTaskService scheduledTaskService) {
        this.metricsCollector = metricsCollector;
        this.scheduledTaskService = scheduledTaskService;
    }

    /**
     * 执行全面健康检查，返回检查结果列表
     */
    public List<HealthCheckResult> performHealthCheck() {
        List<HealthCheckResult> results = new ArrayList<>();

        results.add(checkJvmMemory());
        results.add(checkThreadCount());
        results.add(checkMetricsCollector());
        results.add(checkTaskHistory());
        results.add(checkSystemResources());

        boolean allHealthy = results.stream().allMatch(HealthCheckResult::healthy);
        String status = allHealthy ? "HEALTHY" : "DEGRADED";
        log.info("Health check completed - Status: {}", status);

        return results;
    }

    private HealthCheckResult checkJvmMemory() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long usedMemory = memoryBean.getHeapMemoryUsage().getUsed();
        long maxMemory = memoryBean.getHeapMemoryUsage().getMax();
        double usagePercent = (double) usedMemory / maxMemory * 100;

        boolean healthy = usagePercent < 90;
        String message = String.format("Heap memory usage: %.1f%% (%.0fMB / %.0fMB)",
                usagePercent, usedMemory / 1024.0 / 1024.0, maxMemory / 1024.0 / 1024.0);

        return new HealthCheckResult("jvm_memory", healthy, message);
    }

    private HealthCheckResult checkThreadCount() {
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        int threadCount = threadBean.getThreadCount();
        int peakThreadCount = threadBean.getPeakThreadCount();

        boolean healthy = threadCount < 100;
        String message = String.format("Active threads: %d (peak: %d)", threadCount, peakThreadCount);

        return new HealthCheckResult("thread_count", healthy, message);
    }

    private HealthCheckResult checkMetricsCollector() {
        long totalCollections = metricsCollector.getTotalCollections();
        boolean healthy = totalCollections > 0;
        String message = String.format("Metrics collector - Total collections: %d", totalCollections);

        return new HealthCheckResult("metrics_collector", healthy, message);
    }

    private HealthCheckResult checkTaskHistory() {
        int historySize = scheduledTaskService.getTaskHistorySize();
        boolean healthy = historySize > 0;
        String message = String.format("Task history - Entries: %d", historySize);

        return new HealthCheckResult("task_history", healthy, message);
    }

    private HealthCheckResult checkSystemResources() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        int availableProcessors = osBean.getAvailableProcessors();
        String osName = System.getProperty("os.name");
        String osArch = System.getProperty("os.arch");
        String javaVersion = System.getProperty("java.version");

        String message = String.format("System: %s %s, Processors: %d, Java: %s",
                osName, osArch, availableProcessors, javaVersion);

        return new HealthCheckResult("system_resources", true, message);
    }

    /**
     * 健康检查结果记录
     */
    public record HealthCheckResult(String component, boolean healthy, String message) {
        @Override
        public String toString() {
            String status = healthy ? "OK" : "WARN";
            return String.format("[%s] %s: %s", status, component, message);
        }
    }
}
