package cn.tdvb.model;

import cn.tdvb.entity.TodoGroupStatus;

public record TodoGroupDTO(
    Long id,
    String name,
    String description,
    TodoGroupStatus status,
    String closeUser
) {
}
