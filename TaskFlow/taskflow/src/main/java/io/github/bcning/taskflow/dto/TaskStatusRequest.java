package io.github.bcning.taskflow.dto;

import jakarta.validation.constraints.NotNull;

public class TaskStatusRequest {

    @NotNull(message = "完成状态不能为空")
    private Boolean completed;

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
}
