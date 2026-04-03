package cn.tdvb.service;

import cn.tdvb.entity.TodoItem;
import cn.tdvb.model.TodoItemDTO;
import cn.tdvb.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Transactional(readOnly = true)
    public List<TodoItemDTO> list(Long userId) {
        return todoRepository.findAllByUserIdOrderByIdAsc(userId)
            .stream()
            .map(this::toModel)
            .toList();
    }

    @Transactional
    public TodoItemDTO create(Long userId, String title) {
        TodoItem entity = new TodoItem();
        entity.setTitle(title);
        entity.setCompleted(false);
        entity.setUserId(userId);
        return toModel(todoRepository.save(entity));
    }

    @Transactional
    public Optional<TodoItemDTO> update(Long userId, Long id, String title, Boolean completed) {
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
            entity.isCompleted(),
            entity.getCreateTime(),
            entity.getUpdateTime()
        );
    }
}
