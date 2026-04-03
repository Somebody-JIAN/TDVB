package cn.tdvb.api;

public record CreateTodoRequest(
    String title,
    String summary,
    String detail,
    Integer priority,
    Long todoGroupId
) {
}
