package com.example.taskscheduler.event;

/**
 * 任务执行监听器接口，用于接收任务执行事件通知。
 */
public interface TaskExecutionListener {

    /**
     * 任务开始执行时调用
     */
    void onTaskStarted(TaskExecutionEvent event);

    /**
     * 任务成功完成时调用
     */
    void onTaskCompleted(TaskExecutionEvent event);

    /**
     * 任务执行失败时调用
     */
    void onTaskFailed(TaskExecutionEvent event);
}
