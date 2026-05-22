package com.example.taskscheduler.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存数据统计服务，模拟收集和统计系统指标。
 */
@Service
public class MetricsCollectorService {

    private static final Logger log = LoggerFactory.getLogger(MetricsCollectorService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<String, MetricRecord> metricsStore = new ConcurrentHashMap<>();
    private final AtomicLong totalCollections = new AtomicLong(0);
    private final AtomicInteger currentMemoryUsage = new AtomicInteger(0);

    public void collectMetrics() {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        int cpuUsage = (int) (Math.random() * 100);
        int memoryUsage = (int) (Math.random() * 8192);
        int activeThreads = Thread.activeCount();

        currentMemoryUsage.set(memoryUsage);
        totalCollections.incrementAndGet();

        metricsStore.put("cpu_usage", new MetricRecord("cpu_usage", cpuUsage, "%", timestamp));
        metricsStore.put("memory_usage", new MetricRecord("memory_usage", memoryUsage, "MB", timestamp));
        metricsStore.put("active_threads", new MetricRecord("active_threads", activeThreads, "count", timestamp));

        log.info("Metrics collected at {}: CPU={}%, Memory={}MB, Threads={}",
                timestamp, cpuUsage, memoryUsage, activeThreads);
    }

    public List<MetricRecord> getAllMetrics() {
        return new ArrayList<>(metricsStore.values());
    }

    public MetricRecord getMetric(String name) {
        return metricsStore.get(name);
    }

    public long getTotalCollections() {
        return totalCollections.get();
    }

    public int getCurrentMemoryUsage() {
        return currentMemoryUsage.get();
    }

    public void clearMetrics() {
        metricsStore.clear();
        log.info("All metrics cleared");
    }

    public record MetricRecord(String name, int value, String unit, String timestamp) {
        @Override
        public String toString() {
            return String.format("[%s] %s = %d %s (collected at %s)", name, name, value, unit, timestamp);
        }
    }
}
