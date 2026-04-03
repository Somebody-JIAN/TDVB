package cn.tdvb.model;

import java.time.Instant;

public record TodoItemDTO(
    Long id,
    String title,
    boolean completed,
    Instant createdAt,
    Instant updatedAt
) {
}

