package cn.tdvb.api;

import jakarta.validation.constraints.NotBlank;

public record CreateTodoRequest(@NotBlank String title) {
}

