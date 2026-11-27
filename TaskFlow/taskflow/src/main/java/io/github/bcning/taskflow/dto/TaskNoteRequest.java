package io.github.bcning.taskflow.dto;

import jakarta.validation.constraints.Size;

public class TaskNoteRequest {

    @Size(max = 1000, message = "任务备注长度不能超过 1000 个字符")
    private String note;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
