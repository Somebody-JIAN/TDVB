package cn.tdvb.api;

import cn.tdvb.model.TodoItemDTO;
import cn.tdvb.security.AuthContextService;
import cn.tdvb.security.AuthenticatedUser;
import cn.tdvb.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.StringUtils;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;
    private final AuthContextService authContextService;

    public TodoController(TodoService todoService, AuthContextService authContextService) {
        this.todoService = todoService;
        this.authContextService = authContextService;
    }

    @GetMapping
    public List<TodoItemDTO> listTodos() {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        return todoService.list(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoItemDTO createTodo(@RequestBody @Valid CreateTodoRequest request) {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        String title = resolveTitle(request.summary(), request.title());
        String detail = normalizeDetail(request.detail());
        Integer priority = normalizePriority(request.priority());
        return todoService.create(user.id(), title, detail, priority, request.todoGroupId());
    }

    @PatchMapping("/{id}")
    public TodoItemDTO updateTodo(@PathVariable Long id, @RequestBody UpdateTodoRequest request) {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        String title = resolveUpdateTitle(request.summary(), request.title());
        String detail = normalizeDetail(request.detail());
        Integer priority = normalizePriority(request.priority());
        return todoService.update(user.id(), id, title, detail, priority, request.todoGroupId(), request.completed())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTodo(@PathVariable Long id) {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        if (!todoService.delete(user.id(), id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
    }

    private String resolveTitle(String summary, String title) {
        if (StringUtils.hasText(summary)) {
            return summary.trim();
        }
        if (StringUtils.hasText(title)) {
            return title.trim();
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "summary is required");
    }

    private String resolveUpdateTitle(String summary, String title) {
        if (StringUtils.hasText(summary)) {
            return summary.trim();
        }
        if (StringUtils.hasText(title)) {
            return title.trim();
        }
        return null;
    }

    private String normalizeDetail(String detail) {
        if (!StringUtils.hasText(detail)) {
            return null;
        }
        return detail.trim();
    }

    private Integer normalizePriority(Integer priority) {
        if (priority == null) {
            return null;
        }
        if (priority < 1 || priority > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "priority should be between 1 and 5");
        }
        return priority;
    }
}
