package com.taskpulse.dto;

import com.taskpulse.model.Task;

import java.util.List;

public class TaskListResponseDto {

    private List<Task> tasks;
    private PaginationMetaDto pagination;
    private TaskSummaryDto summary;

    public TaskListResponseDto(List<Task> tasks, PaginationMetaDto pagination, TaskSummaryDto summary) {
        this.tasks = tasks;
        this.pagination = pagination;
        this.summary = summary;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public PaginationMetaDto getPagination() {
        return pagination;
    }

    public TaskSummaryDto getSummary() {
        return summary;
    }

    public static class PaginationMetaDto {
        private int page;
        private int limit;
        private long totalItems;
        private int totalPages;

        public PaginationMetaDto(int page, int limit, long totalItems, int totalPages) {
            this.page = page;
            this.limit = limit;
            this.totalItems = totalItems;
            this.totalPages = totalPages;
        }

        public int getPage() {
            return page;
        }

        public int getLimit() {
            return limit;
        }

        public long getTotalItems() {
            return totalItems;
        }

        public int getTotalPages() {
            return totalPages;
        }
    }
}
