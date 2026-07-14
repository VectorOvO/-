package com.smartstudy.task.factory;

import com.smartstudy.task.dto.TaskRequest;

public record TaskCreationCommand(Long userId, TaskRequest request) {
}
