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
        return todoService.create(user.id(), request.title().trim());
    }

    @PatchMapping("/{id}")
    public TodoItemDTO updateTodo(@PathVariable Long id, @RequestBody UpdateTodoRequest request) {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        return todoService.update(user.id(), id, request.title(), request.completed())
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
}
