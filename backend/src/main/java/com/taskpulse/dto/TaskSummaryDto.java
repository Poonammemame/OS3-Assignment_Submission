package com.taskpulse.dto;

public class TaskSummaryDto {

    private long total;
    private long todo;
    private long inProgress;
    private long done;
    private long overdue;

    public TaskSummaryDto(long total, long todo, long inProgress, long done, long overdue) {
        this.total = total;
        this.todo = todo;
        this.inProgress = inProgress;
        this.done = done;
        this.overdue = overdue;
    }

    public long getTotal() {
        return total;
    }

    public long getTodo() {
        return todo;
    }

    public long getInProgress() {
        return inProgress;
    }

    public long getDone() {
        return done;
    }

    public long getOverdue() {
        return overdue;
    }
}
