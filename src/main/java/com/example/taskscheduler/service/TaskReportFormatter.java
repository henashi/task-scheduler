package com.example.taskscheduler.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务报告格式化服务，负责将任务执行数据格式化为可读报告。
 */
@Service
public class TaskReportFormatter {

    private static final Logger log = LoggerFactory.getLogger(TaskReportFormatter.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MetricsCollectorService metricsCollector;
    private final ScheduledTaskService scheduledTaskService;
    private final TaskExecutionMonitor taskExecutionMonitor;

    public TaskReportFormatter(MetricsCollectorService metricsCollector,
                               ScheduledTaskService scheduledTaskService,
                               TaskExecutionMonitor taskExecutionMonitor) {
        this.metricsCollector = metricsCollector;
        this.scheduledTaskService = scheduledTaskService;
        this.taskExecutionMonitor = taskExecutionMonitor;
    }

    /**
     * 生成完整的任务执行报告
     */
    public String generateFullReport() {
        StringBuilder report = new StringBuilder();
        String timestamp = LocalDateTime.now().format(FORMATTER);

        report.append("=").append("=".repeat(50)).append("\n");
        report.append("TASK SCHEDULER EXECUTION REPORT\n");
        report.append("Generated at: ").append(timestamp).append("\n");
        report.append("=").append("=".repeat(50)).append("\n\n");

        report.append(formatMetricsSection());
        report.append("\n");
        report.append(formatTaskExecutionSection());
        report.append("\n");
        report.append(formatRecentHistorySection());
        report.append("\n");
        report.append(formatSystemInfoSection());

        report.append("=").append("=".repeat(50)).append("\n");
        report.append("END OF REPORT\n");
        report.append("=").append("=".repeat(50)).append("\n");

        return report.toString();
    }

    private String formatMetricsSection() {
        StringBuilder section = new StringBuilder();
        section.append("--- METRICS SUMMARY ---\n");
        section.append("Total collections: ").append(metricsCollector.getTotalCollections()).append("\n");
        section.append("Current memory usage: ").append(metricsCollector.getCurrentMemoryUsage()).append("MB\n\n");

        var allMetrics = metricsCollector.getAllMetrics();
        if (!allMetrics.isEmpty()) {
            section.append("Latest metrics:\n");
            for (var metric : allMetrics) {
                section.append("  ").append(metric).append("\n");
            }
        }

        return section.toString();
    }

    private String formatTaskExecutionSection() {
        StringBuilder section = new StringBuilder();
        section.append("--- TASK EXECUTION STATISTICS ---\n");

        var successCounts = taskExecutionMonitor.getAllSuccessCounts();
        var failureCounts = taskExecutionMonitor.getAllFailureCounts();

        if (!successCounts.isEmpty()) {
            section.append("Success counts:\n");
            for (var entry : successCounts.entrySet()) {
                long avgTime = taskExecutionMonitor.getAverageExecutionTime(entry.getKey());
                section.append(String.format("  %s: %d executions (avg: %dms)\n",
                        entry.getKey(), entry.getValue(), avgTime));
            }
        }

        if (!failureCounts.isEmpty()) {
            section.append("Failure counts:\n");
            for (var entry : failureCounts.entrySet()) {
                section.append(String.format("  %s: %d failures\n", entry.getKey(), entry.getValue()));
            }
        }

        return section.toString();
    }

    private String formatRecentHistorySection() {
        StringBuilder section = new StringBuilder();
        section.append("--- RECENT TASK HISTORY (last 10) ---\n");

        List<String> history = scheduledTaskService.getTaskHistory();
        List<String> recentHistory = history.size() > 10
                ? history.subList(history.size() - 10, history.size())
                : history;

        for (String entry : recentHistory) {
            section.append("  ").append(entry).append("\n");
        }

        return section.toString();
    }

    private String formatSystemInfoSection() {
        StringBuilder section = new StringBuilder();
        section.append("--- SYSTEM INFORMATION ---\n");
        section.append("Java version: ").append(System.getProperty("java.version")).append("\n");
        section.append("OS: ").append(System.getProperty("os.name")).append(" ")
                .append(System.getProperty("os.arch")).append("\n");
        section.append("Available processors: ").append(Runtime.getRuntime().availableProcessors()).append("\n");
        section.append("Max heap memory: ").append(Runtime.getRuntime().maxMemory() / 1024 / 1024).append("MB\n");

        return section.toString();
    }

    /**
     * 打印报告到日志
     */
    public void printReportToLog() {
        String report = generateFullReport();
        log.info("\n{}", report);
    }
}
