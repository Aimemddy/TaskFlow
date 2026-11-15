package io.github.bcning.taskflow.exception;

public class TaskNotFoundException extends RuntimeException{

    public TaskNotFoundException() {
        super("任务不存在");
    }
}
