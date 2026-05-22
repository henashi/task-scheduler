package com.example.taskscheduler.event;

import java.time.LocalDateTime;

/**
 * 任务执行事件，记录任务执行的开始、完成和失败状态。
 */
public class TaskExecutionEvent {

    public enum EventType {
        STARTED, COMPLETED, FAILED
    }

    private final String taskName;
    private final EventType eventType;
    private final LocalDateTime timestamp;
    private final long durationMs;
    private final String message;

    public TaskExecutionEvent(String taskName, EventType eventType) {
        this(taskName, eventType, 0, null);
    }

    public TaskExecutionEvent(String taskName, EventType eventType, long durationMs, String message) {
        this.taskName = taskName;
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
        this.durationMs = durationMs;
        this.message = message;
    }

    public String getTaskName() {
        return taskName;
    }

    public EventType getEventType() {
        return eventType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return String.format("TaskExecutionEvent[task=%s, type=%s, duration=%dms, time=%s]",
                taskName, eventType, durationMs, timestamp);
    }
}
