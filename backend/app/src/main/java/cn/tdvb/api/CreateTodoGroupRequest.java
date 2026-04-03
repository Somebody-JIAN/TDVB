package cn.tdvb.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTodoGroupRequest(
    @NotBlank @Size(max = 128) String name,
    @Size(max = 512) String description
) {
}
