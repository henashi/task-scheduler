package com.example.taskscheduler.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 定时任务服务，定期执行指标收集和报告生成。
 */
@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MetricsCollectorService metricsCollector;
    private final List<String> taskHistory = new ArrayList<>();
    private final Random random = new Random();

    public ScheduledTaskService(MetricsCollectorService metricsCollector) {
        this.metricsCollector = metricsCollector;
    }

    /**
     * 每10秒收集一次系统指标
     */
    @Scheduled(fixedRate = 10000)
    public void collectSystemMetrics() {
        log.info("=== Starting scheduled metrics collection ===");
        metricsCollector.collectMetrics();
        String entry = String.format("[%s] Metrics collection completed", LocalDateTime.now().format(FORMATTER));
        taskHistory.add(entry);
        log.info("=== Metrics collection completed ===");
    }

    /**
     * 每30秒生成一次指标报告
     */
    @Scheduled(fixedRate = 30000)
    public void generateMetricsReport() {
        log.info("=== Generating metrics report ===");
        
        var allMetrics = metricsCollector.getAllMetrics();
        long totalCollections = metricsCollector.getTotalCollections();

        log.info("Report Summary:");
        log.info("  Total collections: {}", totalCollections);
        for (var metric : allMetrics) {
            log.info("  {}", metric);
        }
        log.info("  Current memory usage: {}MB", metricsCollector.getCurrentMemoryUsage());

        String entry = String.format("[%s] Report generated (collections: %d)", 
                LocalDateTime.now().format(FORMATTER), totalCollections);
        taskHistory.add(entry);
        log.info("=== Report generation completed ===");
    }

    /**
     * 每分钟执行一次数据清理任务
     */
    @Scheduled(fixedRate = 60000)
    public void performDataCleanup() {
        log.info("=== Performing data cleanup ===");
        
        int historySize = taskHistory.size();
        log.info("  Task history entries before cleanup: {}", historySize);
        
        // 模拟清理逻辑
        if (historySize > 100) {
            taskHistory.subList(0, historySize - 50).clear();
            log.info("  Cleaned {} old entries", historySize - 50);
        }
        
        String entry = String.format("[%s] Data cleanup completed (history size: %d)", 
                LocalDateTime.now().format(FORMATTER), taskHistory.size());
        taskHistory.add(entry);
        log.info("=== Data cleanup completed ===");
    }

    /**
     * 每15秒处理模拟业务数据
     */
    @Scheduled(fixedRate = 15000)
    public void processBusinessData() {
        log.info("=== Processing business data ===");
        
        int processedItems = random.nextInt(50) + 10;
        log.info("  Processed {} business items", processedItems);
        
        String entry = String.format("[%s] Processed %d business items", 
                LocalDateTime.now().format(FORMATTER), processedItems);
        taskHistory.add(entry);
        log.info("=== Business data processing completed ===");
    }

    public List<String> getTaskHistory() {
        return new ArrayList<>(taskHistory);
    }

    public int getTaskHistorySize() {
        return taskHistory.size();
    }
}
