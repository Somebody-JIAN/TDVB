package cn.tdvb.service;

import cn.tdvb.entity.TodoEntity;
import cn.tdvb.model.TodoItem;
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
    public List<TodoItem> list(Long userId) {
        return todoRepository.findAllByUserIdOrderByIdAsc(userId)
            .stream()
            .map(this::toModel)
            .toList();
    }

    @Transactional
    public TodoItem create(Long userId, String title) {
        TodoEntity entity = new TodoEntity();
        entity.setTitle(title);
        entity.setCompleted(false);
        entity.setUserId(userId);
        return toModel(todoRepository.save(entity));
    }

    @Transactional
    public Optional<TodoItem> update(Long userId, Long id, String title, Boolean completed) {
        Optional<TodoEntity> existing = todoRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        TodoEntity entity = existing.get();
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
        Optional<TodoEntity> existing = todoRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return false;
        }
        todoRepository.delete(existing.get());
        return true;
    }

    private TodoItem toModel(TodoEntity entity) {
        return new TodoItem(
            entity.getId(),
            entity.getTitle(),
            entity.isCompleted(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
