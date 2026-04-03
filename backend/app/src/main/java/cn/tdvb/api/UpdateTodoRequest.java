package cn.tdvb.api;

public record UpdateTodoRequest(
    String title,
    String summary,
    String detail,
    Integer priority,
    Long todoGroupId,
    Boolean completed
) {
}
