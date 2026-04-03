package cn.tdvb.api;

import cn.tdvb.model.TodoGroupDTO;
import cn.tdvb.security.AuthContextService;
import cn.tdvb.security.AuthenticatedUser;
import cn.tdvb.service.TodoGroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/todo-groups")
public class TodoGroupController {

    private final TodoGroupService todoGroupService;
    private final AuthContextService authContextService;

    public TodoGroupController(TodoGroupService todoGroupService, AuthContextService authContextService) {
        this.todoGroupService = todoGroupService;
        this.authContextService = authContextService;
    }

    @GetMapping("/open")
    public List<TodoGroupDTO> listOpenGroups() {
        authContextService.requireCurrentUser();
        return todoGroupService.listOpenGroups();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoGroupDTO create(@RequestBody @Valid CreateTodoGroupRequest request) {
        AuthenticatedUser user = authContextService.requireCurrentUser();
        return todoGroupService.create(
            request.name().trim(),
            request.description() == null ? null : request.description().trim(),
            user.username()
        );
    }
}
