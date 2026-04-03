package cn.tdvb.service;

import cn.tdvb.entity.TodoItem;
import cn.tdvb.entity.TodoGroup;
import cn.tdvb.entity.TodoGroupStatus;
import cn.tdvb.model.TodoItemDTO;
import cn.tdvb.repository.TodoGroupRepository;
import cn.tdvb.repository.TodoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final TodoGroupRepository todoGroupRepository;

    public TodoService(TodoRepository todoRepository, TodoGroupRepository todoGroupRepository) {
        this.todoRepository = todoRepository;
        this.todoGroupRepository = todoGroupRepository;
    }

    @Transactional(readOnly = true)
    public List<TodoItemDTO> list(Long userId) {
        return todoRepository.findAllByUserIdOrderByIdAsc(userId)
            .stream()
            .map(this::toModel)
            .toList();
    }

    @Transactional
    public TodoItemDTO create(Long userId, String title, String detail, Integer priority, Long todoGroupId) {
        TodoItem entity = new TodoItem();
        entity.setTitle(title);
        entity.setDetail(detail);
        entity.setPriority(priority);
        entity.setCompleted(false);
        entity.setUserId(userId);
        entity.setTodoGroup(resolveTodoGroup(todoGroupId));
        return toModel(todoRepository.save(entity));
    }

    @Transactional
    public Optional<TodoItemDTO> update(
        Long userId,
        Long id,
        String title,
        String detail,
        Integer priority,
        Long todoGroupId,
        Boolean completed
    ) {
        Optional<TodoItem> existing = todoRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        TodoItem entity = existing.get();
        if (title != null && !title.isBlank()) {
            entity.setTitle(title.trim());
        }
        if (completed != null) {
            entity.setCompleted(completed);
        }
        if (detail != null) {
            entity.setDetail(detail.trim());
        }
        if (priority != null) {
            entity.setPriority(priority);
        }
        if (todoGroupId != null) {
            entity.setTodoGroup(resolveTodoGroup(todoGroupId));
        }
        return Optional.of(toModel(todoRepository.save(entity)));
    }

    @Transactional
    public boolean delete(Long userId, Long id) {
        Optional<TodoItem> existing = todoRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return false;
        }
        todoRepository.delete(existing.get());
        return true;
    }

    private TodoItemDTO toModel(TodoItem entity) {
        return new TodoItemDTO(
            entity.getId(),
            entity.getTitle(),
            entity.getDetail(),
            entity.getPriority(),
            entity.getTodoGroup() == null ? null : entity.getTodoGroup().getId(),
            entity.getTodoGroup() == null ? null : entity.getTodoGroup().getName(),
            entity.isCompleted(),
            entity.getCreateTime(),
            entity.getUpdateTime()
        );
    }

    private TodoGroup resolveTodoGroup(Long todoGroupId) {
        if (todoGroupId == null) {
            return null;
        }
        TodoGroup todoGroup = todoGroupRepository.findById(todoGroupId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todo group not found"));
        if (todoGroup.getStatus() == TodoGroupStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todo group already completed");
        }
        return todoGroup;
    }
}
