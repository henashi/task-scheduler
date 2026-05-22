package com.example.taskscheduler.service;

import com.example.taskscheduler.event.TaskExecutionEvent;
import com.example.taskscheduler.event.TaskExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 任务执行监控服务，负责任务事件的发布和失败计数。
 */
@Service
public class TaskExecutionMonitor {

    private static final Logger log = LoggerFactory.getLogger(TaskExecutionMonitor.class);

    private final List<TaskExecutionListener> listeners = new ArrayList<>();
    private final Map<String, AtomicInteger> failureCounters = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> successCounters = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> totalExecutionTime = new ConcurrentHashMap<>();
    private static final int FAILURE_THRESHOLD = 5;

    public void addListener(TaskExecutionListener listener) {
        listeners.add(listener);
        log.info("Registered task execution listener: {}", listener.getClass().getSimpleName());
    }

    public void notifyTaskStarted(String taskName) {
        TaskExecutionEvent event = new TaskExecutionEvent(taskName, TaskExecutionEvent.EventType.STARTED);
        for (TaskExecutionListener listener : listeners) {
            try {
                listener.onTaskStarted(event);
            } catch (Exception e) {
                log.warn("Listener {} failed to handle task started event: {}",
                        listener.getClass().getSimpleName(), e.getMessage());
            }
        }
    }

    public void notifyTaskCompleted(String taskName, long durationMs) {
        TaskExecutionEvent event = new TaskExecutionEvent(taskName, TaskExecutionEvent.EventType.COMPLETED, durationMs, null);
        successCounters.computeIfAbsent(taskName, k -> new AtomicLong(0)).incrementAndGet();
        totalExecutionTime.computeIfAbsent(taskName, k -> new AtomicLong(0)).addAndGet(durationMs);
        // 重置失败计数器
        failureCounters.computeIfAbsent(taskName, k -> new AtomicInteger(0)).set(0);

        for (TaskExecutionListener listener : listeners) {
            try {
                listener.onTaskCompleted(event);
            } catch (Exception e) {
                log.warn("Listener {} failed to handle task completed event: {}",
                        listener.getClass().getSimpleName(), e.getMessage());
            }
        }
    }

    public void notifyTaskFailed(String taskName, String errorMessage) {
        TaskExecutionEvent event = new TaskExecutionEvent(taskName, TaskExecutionEvent.EventType.FAILED, 0, errorMessage);
        int failureCount = failureCounters.computeIfAbsent(taskName, k -> new AtomicInteger(0)).incrementAndGet();

        if (failureCount >= FAILURE_THRESHOLD) {
            log.error("ALERT: Task '{}' has failed {} consecutive times! Last error: {}",
                    taskName, failureCount, errorMessage);
        }

        for (TaskExecutionListener listener : listeners) {
            try {
                listener.onTaskFailed(event);
            } catch (Exception e) {
                log.warn("Listener {} failed to handle task failed event: {}",
                        listener.getClass().getSimpleName(), e.getMessage());
            }
        }
    }

    public int getFailureCount(String taskName) {
        AtomicInteger counter = failureCounters.get(taskName);
        return counter != null ? counter.get() : 0;
    }

    public long getSuccessCount(String taskName) {
        AtomicLong counter = successCounters.get(taskName);
        return counter != null ? counter.get() : 0;
    }

    public long getAverageExecutionTime(String taskName) {
        AtomicLong totalTime = totalExecutionTime.get(taskName);
        AtomicLong successCount = successCounters.get(taskName);
        if (totalTime != null && successCount != null && successCount.get() > 0) {
            return totalTime.get() / successCount.get();
        }
        return 0;
    }

    public Map<String, Integer> getAllFailureCounts() {
        Map<String, Integer> result = new ConcurrentHashMap<>();
        for (Map.Entry<String, AtomicInteger> entry : failureCounters.entrySet()) {
            result.put(entry.getKey(), entry.getValue().get());
        }
        return result;
    }

    public Map<String, Long> getAllSuccessCounts() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        for (Map.Entry<String, AtomicLong> entry : successCounters.entrySet()) {
            result.put(entry.getKey(), entry.getValue().get());
        }
        return result;
    }
}
