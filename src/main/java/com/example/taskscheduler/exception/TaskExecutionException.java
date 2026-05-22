package com.example.taskscheduler.exception;

/**
 * 任务执行异常，用于包装定时任务执行过程中发生的错误。
 */
public class TaskExecutionException extends RuntimeException {

    private final String taskName;
    private final long executionTime;

    public TaskExecutionException(String taskName, String message, Throwable cause) {
        super(message, cause);
        this.taskName = taskName;
        this.executionTime = System.currentTimeMillis();
    }

    public TaskExecutionException(String taskName, String message) {
        super(message);
        this.taskName = taskName;
        this.executionTime = System.currentTimeMillis();
    }

    public String getTaskName() {
        return taskName;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    @Override
    public String toString() {
        return String.format("TaskExecutionException[task=%s, message=%s]", taskName, getMessage());
    }
}
