package cn.tdvb.model;

import java.time.Instant;

public record TodoItemDTO(
    Long id,
    String title,
    String detail,
    Integer priority,
    Long todoGroupId,
    String todoGroupName,
    boolean completed,
    Instant createdAt,
    Instant updatedAt
) {
}
